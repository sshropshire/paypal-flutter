import 'package:pigeon/pigeon.dart';

class PayPalWebCheckoutRequest {
  String orderId;
  PayPalWebCheckoutRequest(this.orderId);
}

// Ref: https://github.com/flutter/packages/blob/main/packages/pigeon/example/README.md#hostapi-example
@HostApi()
abstract class PayPalHostApi {
  void configure(String clientId);
  void launchPayPal(PayPalWebCheckoutRequest request);
}

// Ref: https://github.com/flutter/packages/blob/main/packages/pigeon/example/README.md#flutterapi-example
@FlutterApi()
abstract class PayPalFlutterApi {
  void onPayPalResult();
}
