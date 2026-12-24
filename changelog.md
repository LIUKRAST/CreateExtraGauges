Features
- Pulse Gauge: decides when a redstone signal is sent, and for how long. Its menu has six modes ([#136](https://github.com/LIUKRAST/CreateExtraGauges/issues/136), [#137](https://github.com/LIUKRAST/CreateExtraGauges/issues/137), [#138](https://github.com/LIUKRAST/CreateExtraGauges/issues/138)):
  - Pulse: one input sends a number of signals, with the chosen duration and pause
  - Clock: repeats while it is powered, or always when nothing is connected
  - Delay: repeats its input after some time
  - Latch: switches on or off each time it is powered
  - Button and Lever: click the gauge itself, Sneak and click to open its menu
- Linked Analog Lever: a Redstone Link with an Analog Lever, from 0 to 15. Gauges read its strength as a number ([#73](https://github.com/LIUKRAST/CreateExtraGauges/issues/73))
- Mechanical Crafters connected in a shape that is not a rectangle receive the packages of large crafts correctly, each ingredient in its place. Set the width of the gauge to the widest row of the shape ([#134](https://github.com/LIUKRAST/CreateExtraGauges/issues/134))
- Create: Factory Controller: the Integer Selector can be placed in the controller
- Redstone Ports, Rose Quartz Ports, Integer Selectors and Linked Controls connect directly to each other and to the links of Create with the Connection Brush of Deployer, without a gauge in between ([#102](https://github.com/LIUKRAST/CreateExtraGauges/issues/102))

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
