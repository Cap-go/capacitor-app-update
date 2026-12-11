import XCTest
@testable import AppUpdatePlugin

class AppUpdateTests: XCTestCase {
    func testCompareVersionsAscending() {
        XCTAssertEqual(AppUpdate.compareVersions("1.0.0", "1.0.1"), .orderedAscending)
        XCTAssertEqual(AppUpdate.compareVersions("1.9.0", "1.10.0"), .orderedAscending)
        XCTAssertEqual(AppUpdate.compareVersions("1.2", "1.2.1"), .orderedAscending)
        XCTAssertEqual(AppUpdate.compareVersions("1.9.9", "2.0.0"), .orderedAscending)
    }

    func testCompareVersionsSame() {
        XCTAssertEqual(AppUpdate.compareVersions("1.2.0", "1.2.0"), .orderedSame)
        XCTAssertEqual(AppUpdate.compareVersions("1.2", "1.2.0"), .orderedSame)
        XCTAssertEqual(AppUpdate.compareVersions("2.0.0", "2"), .orderedSame)
    }

    func testCompareVersionsDescending() {
        XCTAssertEqual(AppUpdate.compareVersions("2.0.0", "1.9.9"), .orderedDescending)
        XCTAssertEqual(AppUpdate.compareVersions("1.10.0", "1.2.0"), .orderedDescending)
    }

    func testBuildAppStoreURL() {
        XCTAssertEqual(
            AppUpdate.buildAppStoreURL(appId: "1234567890", country: nil)?.absoluteString,
            "https://apps.apple.com/app/id1234567890"
        )
        XCTAssertEqual(
            AppUpdate.buildAppStoreURL(appId: "id1234567890", country: "US")?.absoluteString,
            "https://apps.apple.com/us/app/id1234567890"
        )
        XCTAssertNil(AppUpdate.buildAppStoreURL(appId: "", country: nil))
    }
}
