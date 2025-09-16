import 'paypal_flutter_platform_interface.dart';

class PayPalClient {
  void launchPayPal() {
    PaypalFlutterPlatform.instance.launchPayPal();
  }
}

class PaypalFlutter {
  Future<String?> getPlatformVersion() {
    return PaypalFlutterPlatform.instance.getPlatformVersion();
  }
}
