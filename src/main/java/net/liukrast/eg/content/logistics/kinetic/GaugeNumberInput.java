package net.liukrast.eg.content.logistics.kinetic;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import net.liukrast.deployer.lib.logistics.board.connection.AbstractPanelSupportBehaviour;
import net.liukrast.deployer.lib.logistics.board.connection.PanelConnectionBuilder;
import net.liukrast.deployer.lib.registry.DeployerPanelConnections;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class GaugeNumberInput extends AbstractPanelSupportBehaviour {
    private final Consumer<Integer> onValue;

    public GaugeNumberInput(SmartBlockEntity be, Consumer<Integer> onValue) {
        super(be, () -> false, () -> {});
        this.onValue = onValue;
    }

    @Override
    public void addConnections(PanelConnectionBuilder builder) {
        builder.registerInput(DeployerPanelConnections.NUMBERS);
    }

    @Override
    public void notifyLink() {
        super.notifyLink();
        Integer value = read();
        if(value != null) onValue.accept(value);
    }

    @Nullable
    public Integer read() {
        if(getWorld() == null || getWorld().isClientSide) return null;
        List<Float> values = getAllValues(DeployerPanelConnections.NUMBERS.get());
        if(values == null || values.isEmpty()) return null;
        double total = 0;
        for(Float value : values) total += value;
        return (int) Math.round(Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, total)));
    }
}
