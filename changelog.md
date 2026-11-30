Features
- Function index for the Expression Gauge: click the info icon to browse every function with its signature and a short description, and click one to add it to the expression ([#124](https://github.com/LIUKRAST/CreateExtraGauges/issues/124))
- New Expression Gauge functions: `min`, `max`, `clamp`, `lerp` and `round`
- Datapacks can add Expression Gauge functions, which also appear in the function index. Each function is a file `data/<namespace>/extra_gauges/expression_function/<name>.json`:
  `{ "arguments": ["x", "lo", "hi"], "expression": "min(max(x, lo), hi)", "description": "Limits x between lo and hi" }`
  The expression can use its arguments, every other function and the other datapack functions. Functions that call themselves or have an invalid expression are skipped with a warning in the log. Changes apply when the world is loaded again, not with `/reload`
- Addons can also register Java functions with `ExpressionFunctions.register`

Other changes
- Updated Chinese (simplified) and Traditional Chinese localisation
