import 'pigeon.dart';
export 'pigeon.dart' hide PayPalHostApi, PayPalFlutterApi;

// Ref: https://stackoverflow.com/a/26749379
typedef PayPalResultCallback = void Function(String message);

class PayPalClient implements PayPalFlutterApi {
  PayPalHostApi hostApi = PayPalHostApi();
  PayPalResultCallback? callback;

  Future<void> configure(String clientId) {
    // TODO: move to initializer if possible
    PayPalFlutterApi.setUp(this);
    return hostApi.configure(clientId);
  }

  Future<void> launchPayPal(PayPalWebCheckoutRequest request) {
    return hostApi.launchPayPal(request);
  }

  void setCallback(PayPalResultCallback callback) {
    this.callback = callback;
  }

  @override
  void onPayPalResult() {
    callback?.call(
      "Hola from the SDK! This method is proxied by the SDK from the native layer",
    );
  }
}
