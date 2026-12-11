import Foundation
import UIKit

public enum AppUpdateAvailability: Int {
    case unknown = 0
    case updateNotAvailable = 1
    case updateAvailable = 2
    case updateInProgress = 3
}

public enum AppUpdateResultCode: Int {
    case completed = 0
    case canceled = 1
    case failed = 2
    case notAvailable = 3
    case notAllowed = 4
    case infoMissing = 5
}

public struct AppUpdateInfo {
    public let currentVersionCode: String
    public let currentVersionName: String
    public let availableVersionName: String?
    public let availableVersionReleaseDate: String?
    public let minimumOsVersion: String?
    public let updateAvailability: AppUpdateAvailability

    public func toDictionary() -> [String: Any] {
        var result: [String: Any] = [
            "currentVersionCode": currentVersionCode,
            "currentVersionName": currentVersionName,
            "updateAvailability": updateAvailability.rawValue
        ]
        if let availableVersionName = availableVersionName {
            result["availableVersionName"] = availableVersionName
        }
        if let availableVersionReleaseDate = availableVersionReleaseDate {
            result["availableVersionReleaseDate"] = availableVersionReleaseDate
        }
        if let minimumOsVersion = minimumOsVersion {
            result["minimumOsVersion"] = minimumOsVersion
        }
        return result
    }
}

public enum AppUpdateError: LocalizedError {
    case missingBundleIdentifier
    case invalidLookupURL
    case emptyResponse
    case invalidAppStoreURL
    case missingAppId
    case failedToOpenAppStore

    public var errorDescription: String? {
        switch self {
        case .missingBundleIdentifier:
            return "Unable to determine the app bundle identifier."
        case .invalidLookupURL:
            return "Failed to construct the iTunes Lookup URL."
        case .emptyResponse:
            return "Received an empty response from the iTunes Lookup API."
        case .invalidAppStoreURL:
            return "Failed to construct a valid Apple App Store URL."
        case .missingAppId:
            return "App Store ID is missing. Pass appId or call getAppUpdateInfo() first."
        case .failedToOpenAppStore:
            return "Failed to open the Apple App Store."
        }
    }
}

private struct ITunesLookupResponse: Decodable {
    let resultCount: Int
    let results: [ITunesAppResult]
}

private struct ITunesAppResult: Decodable {
    let version: String?
    let trackId: Int?
    let currentVersionReleaseDate: String?
    let minimumOsVersion: String?
}

@objc public class AppUpdate: NSObject {
    private let lock = NSLock()
    private var cachedTrackId: String?
    private let session: URLSession

    override public init() {
        self.session = URLSession.shared
        super.init()
    }

    init(session: URLSession) {
        self.session = session
        super.init()
    }

    public func getAppUpdateInfo(
        country: String?,
        completion: @escaping (Result<AppUpdateInfo, Error>) -> Void
    ) {
        guard let bundleId = Bundle.main.bundleIdentifier, !bundleId.isEmpty else {
            completion(.failure(AppUpdateError.missingBundleIdentifier))
            return
        }

        let currentVersionName = (Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String) ?? ""
        let currentVersionCode = (Bundle.main.object(forInfoDictionaryKey: "CFBundleVersion") as? String) ?? ""

        fetchLookupResult(bundleId: bundleId, country: country) { [weak self] result in
            switch result {
            case .failure(let error):
                completion(.failure(error))
            case .success(let appResult):
                guard let appResult = appResult else {
                    let info = AppUpdateInfo(
                        currentVersionCode: currentVersionCode,
                        currentVersionName: currentVersionName,
                        availableVersionName: nil,
                        availableVersionReleaseDate: nil,
                        minimumOsVersion: nil,
                        updateAvailability: .updateNotAvailable
                    )
                    completion(.success(info))
                    return
                }

                if let trackId = appResult.trackId {
                    self?.setCachedTrackId(String(trackId))
                }

                let availableVersionName = appResult.version
                let availability: AppUpdateAvailability
                if let available = availableVersionName, !available.isEmpty {
                    let comparison = AppUpdate.compareVersions(currentVersionName, available)
                    availability = comparison == .orderedAscending ? .updateAvailable : .updateNotAvailable
                } else {
                    availability = .unknown
                }

                let info = AppUpdateInfo(
                    currentVersionCode: currentVersionCode,
                    currentVersionName: currentVersionName,
                    availableVersionName: availableVersionName,
                    availableVersionReleaseDate: appResult.currentVersionReleaseDate,
                    minimumOsVersion: appResult.minimumOsVersion,
                    updateAvailability: availability
                )
                completion(.success(info))
            }
        }
    }

    public func openAppStore(
        appId: String?,
        country: String?,
        completion: @escaping (Error?) -> Void
    ) {
        let trimmedAppId = appId?.trimmingCharacters(in: .whitespacesAndNewlines)
        if let explicitId = trimmedAppId, !explicitId.isEmpty {
            openAppStoreURL(appId: explicitId, country: country, completion: completion)
            return
        }

        if let cached = getCachedTrackId(), !cached.isEmpty {
            openAppStoreURL(appId: cached, country: country, completion: completion)
            return
        }

        guard let bundleId = Bundle.main.bundleIdentifier, !bundleId.isEmpty else {
            completion(AppUpdateError.missingAppId)
            return
        }

        fetchLookupResult(bundleId: bundleId, country: country) { [weak self] result in
            switch result {
            case .failure(let error):
                completion(error)
            case .success(let appResult):
                guard let trackId = appResult?.trackId else {
                    completion(AppUpdateError.missingAppId)
                    return
                }
                let trackIdString = String(trackId)
                self?.setCachedTrackId(trackIdString)
                self?.openAppStoreURL(appId: trackIdString, country: country, completion: completion)
            }
        }
    }

    public static func buildAppStoreURL(appId: String, country: String?) -> URL? {
        let trimmedId = appId.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedId.isEmpty else {
            return nil
        }
        let normalizedId = trimmedId.hasPrefix("id") ? String(trimmedId.dropFirst(2)) : trimmedId
        guard !normalizedId.isEmpty else {
            return nil
        }

        let trimmedCountry = country?.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        let urlString: String
        if let countryCode = trimmedCountry, !countryCode.isEmpty {
            urlString = "https://apps.apple.com/\(countryCode)/app/id\(normalizedId)"
        } else {
            urlString = "https://apps.apple.com/app/id\(normalizedId)"
        }
        return URL(string: urlString)
    }

    public static func compareVersions(_ current: String, _ available: String) -> ComparisonResult {
        let currentParts = parseVersionComponents(current)
        let availableParts = parseVersionComponents(available)
        let maxCount = max(currentParts.count, availableParts.count)

        for index in 0..<maxCount {
            let lhs = index < currentParts.count ? currentParts[index] : 0
            let rhs = index < availableParts.count ? availableParts[index] : 0
            if lhs < rhs {
                return .orderedAscending
            }
            if lhs > rhs {
                return .orderedDescending
            }
        }
        return .orderedSame
    }

    private static func parseVersionComponents(_ version: String) -> [Int] {
        let trimmed = version.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else {
            return [0]
        }
        let withoutMetadata = trimmed
            .split(separator: "+", maxSplits: 1, omittingEmptySubsequences: true)
            .first
            .map(String.init) ?? trimmed
        let coreVersion = withoutMetadata
            .split(separator: "-", maxSplits: 1, omittingEmptySubsequences: true)
            .first
            .map(String.init) ?? withoutMetadata

        let parts = coreVersion.split(separator: ".").map { segment -> Int in
            let digits = segment.prefix { $0.isNumber }
            return Int(digits) ?? 0
        }
        return parts.isEmpty ? [0] : parts
    }

    private func fetchLookupResult(
        bundleId: String,
        country: String?,
        completion: @escaping (Result<ITunesAppResult?, Error>) -> Void
    ) {
        var components = URLComponents(string: "https://itunes.apple.com/lookup")
        var queryItems = [URLQueryItem(name: "bundleId", value: bundleId)]
        if let countryCode = country?.trimmingCharacters(in: .whitespacesAndNewlines), !countryCode.isEmpty {
            queryItems.append(URLQueryItem(name: "country", value: countryCode.lowercased()))
        }
        components?.queryItems = queryItems

        guard let url = components?.url else {
            completion(.failure(AppUpdateError.invalidLookupURL))
            return
        }

        var request = URLRequest(url: url)
        request.cachePolicy = .reloadIgnoringLocalAndRemoteCacheData

        let task = session.dataTask(with: request) { data, _, error in
            if let error = error {
                completion(.failure(error))
                return
            }
            guard let data = data else {
                completion(.failure(AppUpdateError.emptyResponse))
                return
            }

            do {
                let decoded = try JSONDecoder().decode(ITunesLookupResponse.self, from: data)
                completion(.success(decoded.results.first))
            } catch {
                completion(.failure(error))
            }
        }
        task.resume()
    }

    private func openAppStoreURL(
        appId: String,
        country: String?,
        completion: @escaping (Error?) -> Void
    ) {
        guard let url = AppUpdate.buildAppStoreURL(appId: appId, country: country) else {
            completion(AppUpdateError.invalidAppStoreURL)
            return
        }

        DispatchQueue.main.async {
            UIApplication.shared.open(url, options: [:]) { success in
                if success {
                    completion(nil)
                } else {
                    completion(AppUpdateError.failedToOpenAppStore)
                }
            }
        }
    }

    private func getCachedTrackId() -> String? {
        lock.lock()
        defer { lock.unlock() }
        return cachedTrackId
    }

    private func setCachedTrackId(_ trackId: String) {
        lock.lock()
        defer { lock.unlock() }
        cachedTrackId = trackId
    }
}
