import Flutter
import UIKit

public class PaypalFlutterPlugin: NSObject, FlutterPlugin {
  public static func register(with registrar: FlutterPluginRegistrar) {
    let channel = FlutterMethodChannel(name: "paypal_flutter", binaryMessenger: registrar.messenger())
    let instance = PaypalFlutterPlugin()
    registrar.addMethodCallDelegate(instance, channel: channel)
  }

  public func handle(_ call: FlutterMethodCall, result: @escaping FlutterResult) {
    switch call.method {
    case "getPlatformVersion":
      result("iOS " + UIDevice.current.systemVersion)
    case "launchPayPal":
      print("Launching PayPal!!!")
      result(nil)
    default:
      result(FlutterMethodNotImplemented)
    }
  }
}
