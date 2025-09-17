import Flutter
import UIKit
import PayPalWebPayments
import CorePayments

public class PaypalFlutterPlugin: NSObject, FlutterPlugin, PayPalHostApi {
    
    var payPalClient: PayPalWebCheckoutClient?
    
    func configure(clientId: String) throws {
        let config = CoreConfig(clientID: clientId, environment: .sandbox)
        payPalClient = PayPalWebCheckoutClient(config: config)
    }
    
    func launchPayPal(request: PayPalWebCheckoutRequest) throws {
        let request = PayPalWebPayments.PayPalWebCheckoutRequest(orderID: request.orderId)
        payPalClient?.start(request: request) { result in
            print(result)
        }
    }
    
    public static func register(with registrar: FlutterPluginRegistrar) {
        let messenger = registrar.messenger()
        let api = PaypalFlutterPlugin()
        PayPalHostApiSetup.setUp(binaryMessenger: messenger, api: api)
    }
}
