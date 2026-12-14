Features
- Function index for the Expression Gauge: click the info icon to browse every function with its signature and a short description, and click one to add it to the expression ([#124](https://github.com/LIUKRAST/CreateExtraGauges/issues/124))
- New Expression Gauge functions: `min`, `max`, `clamp`, `lerp` and `round`
- Datapacks can add Expression Gauge functions, which also appear in the function index. Each function is a file `data/<namespace>/extra_gauges/expression_function/<name>.json`:
  `{ "arguments": ["x", "lo", "hi"], "expression": "min(max(x, lo), hi)", "description": "Limits x between lo and hi" }`
  The expression can use its arguments, every other function and the other datapack functions. Functions that call themselves or have an invalid expression are skipped with a warning in the log. Changes apply when the world is loaded again, not with `/reload`
- Addons can also register Java functions with `ExpressionFunctions.register`
- Counter Gauges can be reset: connect a gauge that outputs redstone and switch the connection to the new Reset type. While the reset signal is on, the counter stays at 0 ([#104](https://github.com/LIUKRAST/CreateExtraGauges/issues/104)). Every redstone output can feed Reset, Create's redstone links and the Linked Lever and Button included. Reset connections are drawn in orange, so they are not mistaken for normal redstone connections
- String Gauges can be disabled with a Reset connection, like Counter Gauges are reset: while the reset signal is on, the gauge outputs an empty string ([#94](https://github.com/LIUKRAST/CreateExtraGauges/issues/94))
- String Gauges join their text inputs in an order you choose: drag the inputs in the new Order row of the screen. New inputs go last, so gauges joined in connection order keep working as before ([#109](https://github.com/LIUKRAST/CreateExtraGauges/issues/109)). Hovering an input shows its current text; hovering a connection with a wrench shows its letter
- String Gauges accept number inputs: the joined text is repeated that many times, like `"ab" * 3` in Python (several numbers are added up and rounded; 0 or less gives an empty string)

Ponder
- New Ponder scene for the String Gauge: rewriting the address of packages leaving a Packager
- The Counter Gauge Ponder shows how to reset it with a Reset connection

Changes
- Logic and Comparator Gauges light a green bulb while their output is on, instead of a red one while it is off
- Counter Gauges light a green bulb when they reach their limit and a red one while they are reset
- Counter Gauges without a limit no longer keep their redstone output always on
- Counter Gauges count the first pulse after being connected. Before, a pulse in the first couple of seconds was missed

Other changes
- Requires Deployer 1.1.0
- Updated Chinese (simplified) and Traditional Chinese localisation
