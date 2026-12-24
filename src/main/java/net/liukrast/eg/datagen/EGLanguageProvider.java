package net.liukrast.eg.datagen;

import net.minecraft.core.registries.Registries;
import net.liukrast.deployer.lib.helper.datagen.DeployerLanguageProviderImpl;
import net.liukrast.eg.ExtraGauges;
import net.liukrast.eg.registry.EGBlocks;
import net.liukrast.eg.registry.EGItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;

public class EGLanguageProvider extends DeployerLanguageProviderImpl {
    public EGLanguageProvider(PackOutput output) {
        super(output, ExtraGauges.CONSTANTS.getModId(), "en_us");
    }

    @Override
    protected void addTranslations() {
        addReplaced("itemGroup.%s", "Create: Extra Gauges");

        ExtraGauges.CONSTANTS.getElementEntries(BuiltInRegistries.ITEM)
                .filter(e -> e.getValue() != EGItems.LED_GAUGE.get())
                .forEach(e -> add(e.getValue().getDescriptionId(), autoName(e.getKey())));
        add(EGItems.LED_GAUGE.get(), "LED Gauge");

        addShiftSummary(EGBlocks.LINKED_LEVER.get().asItem(), "Works like a redstone link but includes a lever. Connects to gauges and sends an update instantly");
        addShiftSummary(EGBlocks.LINKED_ANALOG_LEVER.get().asItem(), "Works like a redstone link but includes an analog lever. Click to raise the strength, Sneak and click to lower it. Connects to gauges and sends its strength as a number");
        addShiftSummary(EGBlocks.LINKED_BUTTON.get().asItem(), "Works like a redstone link but includes a button. Connects to gauges and sends an update instantly");

        addShiftSummary(EGBlocks.REDSTONE_PORT.get().asItem(), "Connects real-world redstone to gauges (only ON/OFF)")
                .addLine("When Wrenched", "Switches from input to output and viceversa");

        addShiftSummary(EGBlocks.ROSE_QUARTZ_PORT.get().asItem(), "Connects real-world redstone to gauges (Number connection, 0-15)")
                .addLine("When Wrenched", "Switches from input to output and viceversa");

        add("create.logistics.filter.shift_click_to_set", "Sneak-Click with item to set");
        add("create.logistics.filter.shift_click_to_replace", "Sneak-Click with item to replace");

        add("create.logistics.logic_gate", "Logic Gate");
        add("create.logistics.int_operation", "Int Operation");
        add("create.logistics.comparator_value", "Select the comparator mode");
        add("create.logistics.counter_threshold", "Choose the threshold");
        add("create.logistics.int_selection", "Select the integer value");

        add("logic_gauge.gate.or", "OR (Activate if any inputs are active)");
        add("logic_gauge.gate.and", "AND (Activate if all inputs are active)");
        add("logic_gauge.gate.nor", "NOR (Activate if all inputs are inactive)");
        add("logic_gauge.gate.nand", "NAND (Activate if any inputs are inactive)");
        add("logic_gauge.gate.xor", "XOR (Activate if active inputs are odd)");
        add("logic_gauge.gate.xnor", "XNOR (Activate if active inputs are even)");

        add("integer_gauge.mode.add", "ADD (Sums all inputs)");
        add("integer_gauge.mode.subtract", "SUBTRACT (Sums all inputs but gives negative result)");
        add("integer_gauge.mode.multiply", "MULTIPLY (Multiplies all inputs)");
        add("integer_gauge.mode.memory", "MEMORY (Saves sum of inputs if redstone is off)");
        add("extra_gauges.integer_gauge.control_speed", "Controls the attached Speed Controller: %s RPM");
        add("extra_gauges.integer_gauge.control_angle", "Controls the attached Gearshift angle: %s°");

        add("comparator_gauge.mode.static", "STATIC (Compares a static value to sum of inputs)");
        add("comparator_gauge.mode.advanced", "ADVANCES (Let's you control which inputs are compared to which)");
        add("comparator_gauge.mode.equals", "Input equals constant");
        add("comparator_gauge.mode.different", "Input differs constant");
        add("comparator_gauge.mode.greater", "Input is greater than constant");
        add("comparator_gauge.mode.greater_equals", "Input is greater than or equals constant");
        add("comparator_gauge.mode.less", "Input is less than constant");
        add("comparator_gauge.mode.less_equals", "Input is less than or equals constant");

        add("comparator_gauge.info.title", "Drag'n drop");
        add("comparator_gauge.info.line_1", "Visualize inputs outside with a wrench,");
        add("comparator_gauge.info.line_2", "then drag them on one side of the equation");

        add("expression_gauge.info.title", "What are variables?");
        add("expression_gauge.info.line_1", "Each connection coming into the gauge");
        add("expression_gauge.info.line_2", "is a unique number you can use for your equations.");
        add("expression_gauge.info.line_3", "Hover a connection with a wrench to see what variable you're looking at");
        add("panel_connection.extra_gauges.reset", "Reset");
        add("extra_gauges.gui.string_panel.order", "Order:");
        add("extra_gauges.gui.string_panel.order.empty", "Connect text inputs to choose their order");
        add("extra_gauges.gui.string_panel.order.drag", "Drag to change the order");
        add("expression_gauge.variable.value", "Value: %s");
        add("expression_gauge.info.open_index", "Click to open the function index");
        add("expression_gauge.function_index.title", "Function Index");
        add("expression_gauge.function_index.operators", "Operators: + - * / % ^");
        add("expression_gauge.function_index.hint", "Click a function to add it to the expression. Datapacks can add more functions");
        add("expression_gauge.function.rgb", "Color from red, green and blue (0-255 each), for the LED Gauge");
        add("expression_gauge.function.hsv", "Color from hue (0-360), saturation and value (0-1), for the LED Gauge");
        add("expression_gauge.function.signal", "Redstone strength from 0 at min to 15 at max; swap min and max to invert it");
        add("expression_gauge.function.min", "The smaller of a and b");
        add("expression_gauge.function.max", "The larger of a and b");
        add("expression_gauge.function.clamp", "x limited between lo and hi");
        add("expression_gauge.function.lerp", "Moves from a to b as t goes from 0 to 1");
        add("expression_gauge.function.round", "Rounds x to the nearest whole number");
        add("expression_gauge.function.and", "Bitwise AND of the whole parts of a and b");
        add("expression_gauge.function.or", "Bitwise OR of the whole parts of a and b");
        add("expression_gauge.function.xor", "Bitwise XOR: bits that are on in only one of a and b");
        add("expression_gauge.function.not", "Bitwise NOT: flips every bit of a");
        add("expression_gauge.function.nand", "NOT of and(a, b)");
        add("expression_gauge.function.nor", "NOT of or(a, b)");
        add("expression_gauge.function.xnor", "NOT of xor(a, b)");
        add("expression_gauge.function.imply", "Bitwise implication: or(not(a), b)");
        add("expression_gauge.function.nimply", "Bitwise non-implication: and(a, not(b))");
        add("expression_gauge.function.shl", "Shifts the bits of a left by n places (a times 2^n)");
        add("expression_gauge.function.shr", "Shifts the bits of a right by n places, keeping the sign");
        add("expression_gauge.function.ushr", "Shifts the bits of a right by n places, filling with zeros");
        add("expression_gauge.function.abs", "Absolute value: x without its sign");
        add("expression_gauge.function.signum", "-1 if x is negative, 0 if zero, 1 if positive");
        add("expression_gauge.function.floor", "Rounds x down to a whole number");
        add("expression_gauge.function.ceil", "Rounds x up to a whole number");
        add("expression_gauge.function.sqrt", "Square root of x");
        add("expression_gauge.function.cbrt", "Cube root of x");
        add("expression_gauge.function.pow", "x raised to the power y, same as x^y");
        add("expression_gauge.function.exp", "e raised to the power x");
        add("expression_gauge.function.expm1", "exp(x) - 1, precise when x is close to 0");
        add("expression_gauge.function.log", "Natural logarithm of x (base e)");
        add("expression_gauge.function.log2", "Logarithm of x in base 2");
        add("expression_gauge.function.log10", "Logarithm of x in base 10");
        add("expression_gauge.function.log1p", "log(1 + x), precise when x is close to 0");
        add("expression_gauge.function.sin", "Sine of x, with x in radians");
        add("expression_gauge.function.cos", "Cosine of x, with x in radians");
        add("expression_gauge.function.tan", "Tangent of x, with x in radians");
        add("expression_gauge.function.cot", "Cotangent of x, with x in radians");
        add("expression_gauge.function.asin", "Arcsine of x, in radians");
        add("expression_gauge.function.acos", "Arccosine of x, in radians");
        add("expression_gauge.function.atan", "Arctangent of x, in radians");
        add("expression_gauge.function.sinh", "Hyperbolic sine of x");
        add("expression_gauge.function.cosh", "Hyperbolic cosine of x");
        add("expression_gauge.function.tanh", "Hyperbolic tangent of x");

        add("create.string_panel.input_in_rewrite_mode", "Input gauge cannot be in rewrite mode");
        add("create.corner_panel.already_input", "This side receives a connection: connect from the other side of the corner");
        add("create.corner_panel.already_output", "This side sends a connection: connect to the other side of the corner");
        add("create.display_collector.set", "Source position selected");
        add("create.display_collector.success", "Successfully bound to source position");

        add("filter_panel.no_filter", "No filter selected");
        add("filter_panel.active", "Filter panel active");

        add("extra_gauges.gui.string_panel.join", "Join:");
        add("extra_gauges.gui.string_panel.regex", "Regex:");
        add("extra_gauges.gui.string_panel.replacement", "Replacement:");

        add("extra_gauges.counter_panel.no_limit", "No limit");
        add("extra_gauges.counter_panel.threshold", "Threshold");

        add("extra_gauges.gui.filter_panel.eject", "Eject filter");

        add("extra_gauges.gui.variable_connection.info_header", "Selected connection");
        add("extra_gauges.gui.variable_connection.name", "Variable:");
        add("extra_gauges.gui.variable_connection.source", "From:");

        add("extra_gauges.gui.factory_panel.crafting_input_tip_1", "mechanical crafters (%s blocks wide)");
        add("extra_gauges.gui.factory_panel.crafting_input_tip_2", "Minimum height: %s blocks");
        add("extra_gauges.gui.factory_panel.auto_crafting_input", "Recipe too big to render");
        add("extra_gauges.gui.factory_panel.extend_width", "Extend width (%s)");
        add("extra_gauges.gui.factory_panel.reduce_width", "Reduce width (%s)");
        add("extra_gauges.gui.passive_panel.no_recipe", "Missing recipe");

        add("extra_gauges.gui.range_panel.invert", "Invert output");
        add("extra_gauges.gui.range_panel.inverted", "Output inverted");
        add("extra_gauges.gui.dial_panel.min", "Min");
        add("extra_gauges.gui.dial_panel.max", "Max");
        add("extra_gauges.gui.dial_panel.min_hint", "The needle is at the start up to this value");
        add("extra_gauges.gui.dial_panel.max_hint", "The needle is at the end from this value");
        add("extra_gauges.gui.overflow_panel.start", "Start above");
        add("extra_gauges.gui.overflow_panel.start_hint", "Starts sending the excess away when the stock goes above this");
        add("extra_gauges.gui.overflow_panel.stop", "Stop at");
        add("extra_gauges.gui.overflow_panel.stop_hint", "Stops when the stock is down to this");
        add("extra_gauges.gui.overflow_panel.address", "Send to");
        add("extra_gauges.gui.overflow_panel.address_hint", "The address the excess is sent to");
        add("extra_gauges.overflow_panel.no_item", "Click with an item to set it");
        add("extra_gauges.overflow_panel.draining", "(sending the excess)");
        add("extra_gauges.gui.pulse_panel.mode.pulse", "Pulse");
        add("extra_gauges.gui.pulse_panel.mode.pulse.hint", "Sends a number of signals when it is powered");
        add("extra_gauges.gui.pulse_panel.mode.clock", "Clock");
        add("extra_gauges.gui.pulse_panel.mode.clock.hint", "Repeats while it is powered, or always when nothing is connected");
        add("extra_gauges.gui.pulse_panel.mode.delay", "Delay");
        add("extra_gauges.gui.pulse_panel.mode.delay.hint", "Repeats its input after some time");
        add("extra_gauges.gui.pulse_panel.mode.latch", "Latch");
        add("extra_gauges.gui.pulse_panel.mode.latch.hint", "Switches on or off each time it is powered");
        add("extra_gauges.gui.pulse_panel.mode.button", "Button");
        add("extra_gauges.gui.pulse_panel.mode.button.hint", "Click the gauge to send a signal. Sneak and click to open this menu");
        add("extra_gauges.gui.pulse_panel.mode.lever", "Lever");
        add("extra_gauges.gui.pulse_panel.mode.lever.hint", "Click the gauge to switch it. Sneak and click to open this menu");
        add("extra_gauges.gui.pulse_panel.on", "On for");
        add("extra_gauges.gui.pulse_panel.off", "Off for");
        add("extra_gauges.gui.pulse_panel.delay", "Delay");
        add("extra_gauges.gui.pulse_panel.repeats", "Times");
        add("extra_gauges.gui.pulse_panel.ticks", "%s ticks (%s seconds)");
        add("extra_gauges.pulse_panel.click_to_press", "Click to press, Sneak and click to configure");
        add("extra_gauges.gui.led_panel.mode", "Mode");
        add("extra_gauges.gui.led_panel.mode.on_off", "On / Off");
        add("extra_gauges.gui.led_panel.mode.states", "States");
        add("extra_gauges.gui.led_panel.mode.rgb", "RGB");
        add("extra_gauges.gui.led_panel.mode.hint", "Click or scroll to change the mode");
        add("extra_gauges.gui.led_panel.on", "On");
        add("extra_gauges.gui.led_panel.off", "Off");
        add("extra_gauges.gui.led_panel.states", "%s of %s");
        add("extra_gauges.gui.led_panel.add_state", "Add a state");
        add("extra_gauges.gui.led_panel.remove_state", "Remove the last state");

        // PASSIVE & EXTENDED
        createPonder(
                "passive_gauge", "Using Passive Gauges to optimize Automated Recipes",
                "Passive gauges work just like §9Factory §9gauges§r...",
                "...but you don't need to set the §9amount §rof items to produce.",
                "When the pickaxe gauge asks for sticks...",
                "...the passive gauge crafts §9exactly §9what §9is §9needed§r.",
                "Once the pickaxe recipe is satisfied, the passive gauge §cstops§r."
        );

        createPonder(
                "expanded_factory_recipes", "Crafting items on larger auto-crafters",
                "With §9Extra §9Gauges§r, factory gauges can craft on larger auto crafters.",
                "Larger auto crafter setups are obviously needed.",
                "But smaller recipes can also match larger auto crafter setups, by increasing the §9width §rin the §eGUI§r.",
                "Don't get scared about your setup height, as soon as it matches the minimum required for the recipe, you're good to go!"
        );

        createPonder(
                "logic_gauge", "Transmit redstone with the logic gauge",
                "Logic gauges can transmit redstone through their connections...",
                "...click on the Logic panel to open its menu...",
                "...press [+] to add a connection...",
                "...and select another gauge.",
                "The connection can be removed by left-clicking it with a wrench.",

                "Some blocks, like levers, can send redstone to a gauge, others can receive it from one",
                "The same [+] icon in the menu can be used to connect to those...",
                "...the arrow always points from the block that sends to the block that receives",

                "By holding right-click, you can change the logic gate...",
                "...and when redstone starts flowing in the gauge...",
                "...it decides whether to output redstone or not."
        );

        createPonder(
                "integer_gauge", "Transmit integers with the integer gauge",
                "Int gauges can transmit integers §7(non-decimal numbers)§r through their connections...",
                "...click on the int panel to open its menu...",
                "...press [+] to add a connection...",
                "...and select another gauge.",
                "The connection can be removed by left-clicking it with a wrench.",

                "Some blocks can send numbers to a gauge, others can receive them from one",
                "The same [+] icon in the menu can be used to connect to those...",
                "...the arrow always points from the block that sends to the block that receives",

                "By holding right-click, you can change the operation...",
                "...and when numbers start flowing into the gauge...",
                "All operations are calculated on integers, so the result will not have any decimal part",
                "A special operation, memory, will be covered in the next ponder",

                "When an int gauge receives redstone through a connection...",
                "...it pauses and outputs 0 until the signal stops"
        );

        createPonder(
                "integer_gauge_memory", "Memorize numbers with the integer gauge",
                "Int gauges have a special memory operation",
                "When the number flowing into the gauge changes, the gauge instantly memorizes it...",
                "...but when redstone is flowing inside the gauge...",
                "...any change is not updated, and the gauge will now store the number forever...",
                "...until unlocked again."
        );

        createPonder(
                "comparator_gauge", "Compare numbers with the comparator gauge",
                "First, make sure the comparator gauge is receiving numbers...",
                "...then open the menu to set the constant and the comparison operator.",
                "The comparator gauge will now check if the input matches your condition...",
                "...and output redstone.",
                "Hold right-click to switch into advanced mode",
                "When connecting multiple connections, each one will have a name.",
                "You can check the name by holding a wrench on the connection",
                "The two connections are now available in a new GUI.",
                "You can drag'n drop the connections on each side of the operator...",
                "a < b"
        );

        createPonder(
                "counter_gauge", "Count inputs with the counter gauge",
                "Counter gauge will well... count redstone inputs!",
                "...because we all know you can't even count to 10.",
                "Every time a redstone input arrives to the gauge...",
                "...it will add 1.",
                "Hold right-click to set the threshold...",
                "...when the count reaches the threshold...",
                "...the gauge will transmit redstone.",
                "Counter gauges also send the current count to gauges that read numbers",
                "In case you want to reset the gauge before reaching the threshold...",
                "...using a wrench you can change to reset mode"
        );

        createPonder(
                "string_gauge", "Format text with the string gauge",
                "String gauges transfer text through their connections",
                "Open the menu, click on the [+] icon...",
                "...and click on a source you want to read text from.",
                "Other gauges also transfer text.",
                "✖ False",
                "0",
                "Open the menu and select a join value...",
                "...the gauge will now join all the inputs in one sentence",
                "Select a regex and a replacement...",
                "...the gauge will check for text matching the regex expression...",
                "...and replace every occurrence with the replacement.",
                "String gauge can also export redstone and number data...",
                "When the text is similar to a number, it will automatically be converted.",
                "Same goes for redstone."
        );

        createPonder(
                "string_gauge_rewrite", "Using string gauges to rewrite package addresses",
                "String gauges can also be used to change package addresses...",
                "A package must be already created before in the container",
                "§cHello!",
                "Open the string gauge menu, setup a regex and a replacement...",
                "When the packager is powered, the package leaves with the new address",
                "§9Hello?"
        );

        createPonder(
                "expression_gauge", "Calculate expressions with the Expression gauge",
                "Complex expressions can be evaluated with an expression gauge",
                "Open the menu and click [+] to add a connection...",
                "...then press on the panel you want to get data from.",
                "Some other panels can instead read data from your gauge.",
                "Each connection flowing into the expression gauge gets its own name...",
                "Set-up a mathematical expression inside the gauge...",
                "a + log(b) - sqrt(2)",

                "When an expression gauge receives redstone through a connection...",
                "...it pauses and outputs 0 until the signal stops"
        );

        createPonder(
                "filter_gauge", "Simplify recipes with the Filter gauge",
                "Filter gauges can be used as input for factory gauges...",
                "...to find multiple candidates for a recipe.",
                "Add a filter with all the items that can be used in your recipe...",
                "...and put at least 1 item matching the filter in your network",
                "You can now connect the factory gauge, open the menu and setup the recipe.",
                "When 8 oak planks are missing...",
                "...it will try to look up for other items matching the filter...",
                "...and update the recipe."
        );

        
        createPonder(
                "display_collector","Using the display collector to gather text data",
                "The display collector can send text data to gauges",
                "Click on the source you want to gather text from...",
                "...and place your display collector.",
                "Open a gauge and connect it to the display collector",
                "Once linked, the display collector sends the text of its source to the gauge"
        );


        createPonder(
                "dial_gauge", "Showing numbers with the Dial Gauge",
                "The Dial Gauge shows a number with a needle",
                "Connect it to a source of numbers",
                "In the menu, §9Min§r and §9Max§r set the values at the two ends of the dial",
                "The needle points left at Min and turns upward as the value grows",
                "Values outside the range stop the needle at the nearest end",
                "Other gauges can read the Dial's value as a number or as text"
        );

        createPonder(
                "led_gauge", "Lighting up colours with the LED Gauge",
                "The LED Gauge lights up in a colour chosen by its input",
                "In §9On §9/ §9Off§r mode, it uses one colour when it gets redstone and another when it doesn't",
                "Open its menu to change the mode",
                "In §9States§r mode, the input number picks a colour from a list...",
                "...which you can edit in the menu",
                "In §9RGB§r mode, the number itself is the colour",
                "An Expression Gauge can build it with §9rgb(r, §9g, §9b)§r or §9hsv(h, §9s, §9v)§r",
                "rgb(255, 128, 0)"
        );

        createPonder(
                "overflow_gauge", "Sending away excess items with the Overflow Gauge",
                "The Overflow Gauge sends items away when you have too many of them",
                "Like a Factory Gauge, it has to be tuned to a §9Stock §9Link§r before you place it",
                "Click it with an item to choose what to watch",
                "In the menu, set §9Start §9above§r, §9Stop §9at§r and the address the excess is sent to",
                "Trash",
                "When the stock goes above Start, the gauge starts sending the excess away...",
                "...until it drops to Stop at",
                "Redstone §cpauses§r the gauge"
        );

        createPonder(
                "pulse_gauge", "Timing redstone with the Pulse Gauge",
                "The Pulse Gauge decides when a redstone signal is sent, and for how long",
                "In §9Pulse§r mode, one input sends as many signals as you want. Set how long they last in the menu",
                "A §9Clock§r repeats while it is powered, or always when nothing is connected",
                "§9Delay§r repeats its input after some time...",
                "...and §9Latch§r switches on or off each time it is powered",
                "As a §9Button§r or a §9Lever§r, you click the gauge itself",
                "Sneak and click to open its menu"
        );

        createPonder(
                "nixie_gauge", "Writing text with the Nixie Gauge",
                "Each Nixie Gauge cell shows a single character",
                "Cells placed side by side join into one display",
                "Connect a source of text to the first cell of the row...",
                "CREATE",
                "...and the text is spread across it, one character per cell",
                "A cell that doesn't line up with the row starts a display of its own",
                "Redstone shows up as §91§r or §90§r"
        );

        createPonder(
                "integer_gauge_speed_controller", "Controlling a Rotation Speed Controller with the Integer Gauge",
                "When placing an Integer Gauge on a Rotation Speed Controller...",
                "...it will start controlling it",
                "Connect an integer output...",
                "...and the Integer Gauge will change the rotation speed"
        );

        createPonder(
                "integer_gauge_sequenced_gearshift", "Controlling a Sequenced Gearshift with the Integer Gauge",
                "When placing an Integer Gauge on a Sequenced Gearshift...",
                "...it will start controlling it",
                "Connect an integer output...",
                "...and the Integer Gauge will change the angle"
        );

        createPonder(
                "corner_gauge", "Turning corners with the Corner Gauge",
                "Gauge connections can't reach around the edge of a block",
                "Place a Corner Gauge next to an edge...",
                "...and its twin appears on the other side",
                "Next to an outer edge, the twin wraps around to the side of the block",
                "Connect them like any other gauge",
                "Signals going into one twin come out of the other",
                "Click a Corner Gauge with a §9Wrench§r to move its twin to the other edge"
        );

    }
}
