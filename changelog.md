Features
- Create: Factory Controller: the Integer Selector can be placed in the controller
- Redstone Ports, Rose Quartz Ports, Integer Selectors and Linked Controls connect directly to each other and to the links of Create with the Gauge Connector of Deployer, without a gauge in between ([#102](https://github.com/LIUKRAST/CreateExtraGauges/issues/102))

Fixes
- Opening the Ponder of a gauge no longer crashes next to some mods ([#142](https://github.com/LIUKRAST/CreateExtraGauges/issues/142))
- Corner Gauge: one side receives a single connection and the other side sends it onward, to as many gauges and links as needed. Connections that would do nothing, such as a second input on the other side, are refused with a message. Connections already made are kept ([#140](https://github.com/LIUKRAST/CreateExtraGauges/issues/140))
- Corner Gauge: connections have the right color also when the output is connected before the input ([#139](https://github.com/LIUKRAST/CreateExtraGauges/issues/139))
- Nixie Gauge: the text is no longer hidden by the glass with Iris installed ([#143](https://github.com/LIUKRAST/CreateExtraGauges/issues/143))
- Rose Quartz Port: no longer updates its neighbours over and over when it receives more than 15
- Redstone Ports and Rose Quartz Ports placed or turned with a Wrench next to a powered block send the signal right away, instead of waiting for it to change

Other changes
- Requires Deployer 1.4.0
- Updated Simplified Chinese localisation
