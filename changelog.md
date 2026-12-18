Features
- Dial Gauge: a needle that shows a number between the Min and Max set in its menu
- LED Gauge: a colored light for control panels, with three modes chosen in its menu ([#62](https://github.com/LIUKRAST/CreateExtraGauges/issues/62)):
  - On / Off: one color while the input is on, another while it is off
  - States: a list of up to 8 colors, the input number picks one (0 is the first)
  - RGB: the input number is the color itself, as 0xRRGGBB
- Nixie Gauge: shows text one character per cell, like Nixie Tubes. Cells placed next to each other join into a row, either horizontal or vertical: a new cell joins a row that is already formed before pairing with another single cell, so a cell that touches a horizontal row from above or below stays on its own. Connect text, numbers or redstone to any cell and the whole row shows it from the first cell
- Corner Gauge: carries connections around corners. Place it next to an edge of the block it sits on: a twin appears on the other side of the edge, on the side of the block (outer corner) or on the wall above (inner corner), with a cable between them. Connect one gauge to one of the two (each takes a single input) and connect the other onward: signals and Factory Gauge ingredients pass as if the two gauges were connected directly. Click it with a Wrench to move the twin to the other edge. Breaking either one removes both
- New Expression Gauge functions `rgb(r, g, b)` and `hsv(h, s, v)`, to build colors for the LED Gauge
- New Expression Gauge function `signal(x, min, max)`: turns a number into a redstone strength, 0 at or below min, 15 at or above max, values in between spread over 0-15 (`signal(a, 20, 35)` gives 6 for an input of 26). Swap min and max to invert it. Connect the gauge to a Rose Quartz Port for an analog redstone signal ([#113](https://github.com/LIUKRAST/CreateExtraGauges/issues/113))
- Overflow Gauge: the opposite of a Factory Gauge. When the stock of its item goes above Start, it sends the excess to an address until the stock is back at Stop, for example extra cobblestone to a crusher. A redstone signal pauses it. Place a Factory Gauge and an Overflow Gauge on the same item to keep its stock between two values ([#65](https://github.com/LIUKRAST/CreateExtraGauges/issues/65))
- Integer Gauges control Rotation Speed Controllers and Sequenced Gearshifts: place one directly on the block and it switches to a different look, without the mode box, and shows what it controls when looked at. Connect other gauges to it as usual ([#85](https://github.com/LIUKRAST/CreateExtraGauges/issues/85)):
  - Rotation Speed Controller: the gauge value is the target speed, within the server's speed limit
  - Sequenced Gearshift: the gauge value is a target angle in degrees. When it changes, the gearshift turns by the difference, forward or back (90 then 45 turns 90° forward, then 45° back). While the gauge is attached, the gearshift's own program and redstone input are ignored. If its input stops mid-turn, it only counts the degrees it actually turned and finishes the turn when the rotation comes back. Removing the gauge makes the current position the new 0°
- Expression Gauge: hover a variable letter in its menu to see the gauge it comes from, by its name, and its current value. Name the source gauges to tell the variables apart ([#133](https://github.com/LIUKRAST/CreateExtraGauges/issues/133))
- Gauges can be named, and their inputs listed and disconnected from their menu, through Deployer. Expression and String Gauges show their expression or text when looked at, and the Wrench on a connection shows the name of its source ([#82](https://github.com/LIUKRAST/CreateExtraGauges/issues/82))

Ponder
- New Ponder scenes for the Dial, LED, Overflow, Nixie and Corner Gauges, and for the Integer Gauge controlling Rotation Speed Controllers and Sequenced Gearshifts (also listed on those two blocks)

Fixes
- The Filter Gauge switches to another matching item when the current one runs low, also when it feeds several Factory Gauges, such as Deployer setups. Before, it only switched if a single item type could cover every connected gauge at once, so with several gauges it often never switched
- Display Collectors update right away when any source they read from changes, not only Belt Tunnels, and no longer lose their source after a restart. Based on the Extra Gauges fork by jetstrike
- Corner Gauges keep their twin when copied with a schematic or moved to a Sable sub-level
- Dedicated servers no longer load two client-only mixins

Other changes
- Requires Deployer 1.3.0
- Updated Traditional Chinese localisation
