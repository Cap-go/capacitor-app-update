import Foundation
import Capacitor

@objc(AppUpdatePlugin)
public class AppUpdatePlugin: CAPPlugin, CAPBridgedPlugin {
    private let pluginVersion: String = "9.0.0"
    public let identifier = "AppUpdatePlugin"
    public let jsName = "AppUpdate"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "getAppUpdateInfo", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "openAppStore", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "performImmediateUpdate", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "startFlexibleUpdate", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "completeFlexibleUpdate", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getPluginVersion", returnType: CAPPluginReturnPromise)
    ]

    private let implementation = AppUpdate()

    @objc func getAppUpdateInfo(_ call: CAPPluginCall) {
        let country = call.getString("country")
        implementation.getAppUpdateInfo(country: country) { result in
            switch result {
            case .success(let info):
                call.resolve(info.toDictionary())
            case .failure(let error):
                call.reject(error.localizedDescription, nil, error)
            }
        }
    }

    @objc func openAppStore(_ call: CAPPluginCall) {
        let appId = call.getString("appId")
        let country = call.getString("country")
        implementation.openAppStore(appId: appId, country: country) { error in
            if let error = error {
                call.reject(error.localizedDescription, nil, error)
            } else {
                call.resolve()
            }
        }
    }

    @objc func performImmediateUpdate(_ call: CAPPluginCall) {
        call.resolve([
            "code": AppUpdateResultCode.notAvailable.rawValue
        ])
    }

    @objc func startFlexibleUpdate(_ call: CAPPluginCall) {
        call.resolve([
            "code": AppUpdateResultCode.notAvailable.rawValue
        ])
    }

    @objc func completeFlexibleUpdate(_ call: CAPPluginCall) {
        call.unimplemented("Flexible updates are only available on Android.")
    }

    @objc func getPluginVersion(_ call: CAPPluginCall) {
        call.resolve([
            "version": self.pluginVersion
        ])
    }
}
