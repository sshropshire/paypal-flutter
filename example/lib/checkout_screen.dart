import 'dart:async';
import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:http/http.dart' as http;
import 'package:paypal_flutter/paypal_flutter.dart';

const String CLIENT_ID =
    "AQTfw2irFfemo-eWG4H5UY-b9auKihUpXQ2Engl4G1EsHJe2mkpfUv_SN3Mba0v3CfrL6Fk_ecwv9EOo";

class CheckoutScreen extends StatefulWidget {
  const CheckoutScreen({super.key});

  @override
  State<CheckoutScreen> createState() => _CheckoutScreenState();
}

class _CheckoutScreenState extends State<CheckoutScreen> {
  final _payPalClient = PayPalClient();

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        backgroundColor: Theme.of(context).colorScheme.inversePrimary,
        title: Text("Checkout"),
      ),
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.start,
          children: <Widget>[
            Card.outlined(
              child: Padding(
                padding: EdgeInsets.all(8),
                child: Row(
                  children: [
                    Image.asset("images/gold.jpeg", width: 50, height: 50),
                    Expanded(child: Text("10 Credit Points")),
                    Text("\$19.99"),
                  ],
                ),
              ),
            ),
            ElevatedButton(
              onPressed: () {
                launchPayPal();
              },
              child: Text('Launch PayPal'),
            ),
          ],
        ),
      ),
    );
  }

  void launchPayPal() async {
    print('Launching PayPal...');
    final response = await createOrder();

    final statusCode = response.statusCode;
    print("Status: $statusCode");
    if (statusCode == 201) {
      final responseJson = jsonDecode(response.body) as Map<String, dynamic>;
      final orderId = responseJson['id'] as String;
      print("Order Created with Id: $orderId");
      _payPalClient.setCallback((value) {
        switch (value) {
          case PayPalWebCheckoutSuccess(payerId: var payerId):
            print("Order Success! OrderId: $orderId PayerId: $payerId");
        }
      });

      await _payPalClient.configure(CLIENT_ID);
      await _payPalClient.launchPayPal(
        PayPalWebCheckoutRequest(orderId: orderId),
      );
    } else {
      print("FAILURE: Unable to Create an Order.");
    }
  }

  Future<http.Response> createOrder() async {
    final createOrderUrl = Uri.parse(
      'https://ppcp-mobile-demo-sandbox-87bbd7f0a27f.herokuapp.com/orders',
    );
    final order = {
      "intent": "AUTHORIZE",
      "purchaseUnits": [
        {
          "amount": {"currencyCode": "USD", "value": "10.99"},
        },
      ],
    };

    final headers = <String, String>{'Content-Type': 'application/json'};

    return http.post(createOrderUrl, body: jsonEncode(order), headers: headers);
  }
}
