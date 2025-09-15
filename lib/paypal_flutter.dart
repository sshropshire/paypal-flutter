
import 'paypal_flutter_platform_interface.dart';

class PaypalFlutter {
  Future<String?> getPlatformVersion() {
    return PaypalFlutterPlatform.instance.getPlatformVersion();
  }
}
