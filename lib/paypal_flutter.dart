import 'paypal_flutter_platform_interface.dart';

class PayPalWebCheckoutRequest {
  String orderId;
  PayPalWebCheckoutRequest(this.orderId);
}

class PayPalClient {
  void configure(String clientId) {
    PaypalFlutterPlatform.instance.configure(clientId);
  }

  void launchPayPal(PayPalWebCheckoutRequest request) {
    PaypalFlutterPlatform.instance.launchPayPal();
  }
}

class PaypalFlutter {
  Future<String?> getPlatformVersion() {
    return PaypalFlutterPlatform.instance.getPlatformVersion();
  }
}
