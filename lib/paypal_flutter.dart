import 'paypal_flutter_platform_interface.dart';
import 'paypal_web_checkout_request.dart';

export 'paypal_web_checkout_request.dart';

class PayPalClient {
  Future<void> configure(String clientId) {
    return PaypalFlutterPlatform.instance.configure(clientId);
  }

  Future<void> launchPayPal(PayPalWebCheckoutRequest request) {
    return PaypalFlutterPlatform.instance.launchPayPal(request);
  }
}

class PaypalFlutter {
  Future<String?> getPlatformVersion() {
    return PaypalFlutterPlatform.instance.getPlatformVersion();
  }
}
