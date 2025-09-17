import Flutter
import UIKit
import PayPalWebPayments
import CorePayments

public class PaypalFlutterPlugin: NSObject, FlutterPlugin, PayPalHostApi {
    
    let flutterApi: PayPalFlutterApi
    var payPalClient: PayPalWebCheckoutClient?
    
    init(flutterApi: PayPalFlutterApi) {
        self.flutterApi = flutterApi
        self.payPalClient = nil
    }
    
    func configure(clientId: String) throws {
        let config = CoreConfig(clientID: clientId, environment: .sandbox)
        payPalClient = PayPalWebCheckoutClient(config: config)
    }
    
    func launchPayPal(request: PayPalWebCheckoutRequest) throws {
        let request = PayPalWebPayments.PayPalWebCheckoutRequest(orderID: request.orderId)
        payPalClient?.start(request: request) { [weak self] result in
            switch result {
            case .success(let payPalResult):
                let flutterResult =
                    PayPalWebCheckoutSuccess(orderId: payPalResult.orderID, payerId: payPalResult.payerID)
                self?.flutterApi.onPayPalResult(result: flutterResult) { _ in /* do nothing */ }
            case .failure(let error):
                // TODO: implement
                break
            }
        }
    }
    
    public static func register(with registrar: FlutterPluginRegistrar) {
        let messenger = registrar.messenger()
        let flutterApi = PayPalFlutterApi(binaryMessenger: messenger)
        let api = PaypalFlutterPlugin(flutterApi: flutterApi)
        PayPalHostApiSetup.setUp(binaryMessenger: messenger, api: api)
    }
}
