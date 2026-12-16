package net.liukrast.eg.mixin;

import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import com.simibubi.create.content.kinetics.transmission.sequencer.Instruction;
import com.simibubi.create.content.kinetics.transmission.sequencer.InstructionSpeedModifiers;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlockEntity;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencerInstructions;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.liukrast.eg.content.logistics.kinetic.GaugeNumberInput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(SequencedGearshiftBlockEntity.class)
public abstract class SequencedGearshiftBlockEntityMixin extends SplitShaftBlockEntity {
    @Shadow int currentInstruction;
    @Shadow public abstract boolean isIdle();
    @Shadow public abstract void run(int instructionIndex);

    @Unique private GaugeNumberInput extra_gauges$input;
    @Unique private Instruction extra_gauges$turn;
    @Unique private int extra_gauges$modifier;
    @Unique private int extra_gauges$angle;
    @Unique private int extra_gauges$target;

    public SequencedGearshiftBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(method = "addBehaviours", at = @At("TAIL"))
    private void addBehaviours(List<BlockEntityBehaviour> behaviours, CallbackInfo ci) {
        behaviours.add(extra_gauges$input = new GaugeNumberInput(this, value -> extra_gauges$target = value));
    }

    @Unique
    private boolean extra_gauges$gaugeControlled() {
        return extra_gauges$input != null && !extra_gauges$input.getLinkedPanels().isEmpty();
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void tick(CallbackInfo ci) {
        if(level == null || level.isClientSide) return;
        if(!extra_gauges$gaugeControlled() || !isIdle() || getSpeed() == 0) return;
        int delta = extra_gauges$target - extra_gauges$angle;
        if(delta == 0) return;
        extra_gauges$modifier = delta > 0 ? 1 : -1;
        extra_gauges$turn = new Instruction(SequencerInstructions.TURN_ANGLE,
                delta > 0 ? InstructionSpeedModifiers.FORWARD : InstructionSpeedModifiers.BACK, Math.abs(delta));
        extra_gauges$angle = extra_gauges$target;
        run(0);
    }

    @Inject(method = "getInstruction", at = @At("HEAD"), cancellable = true)
    private void getInstruction(int instructionIndex, CallbackInfoReturnable<Instruction> cir) {
        if(extra_gauges$turn == null) return;
        cir.setReturnValue(instructionIndex == 0 ? extra_gauges$turn : null);
    }

    @Inject(method = "getModifier", at = @At("HEAD"), cancellable = true)
    private void getModifier(CallbackInfoReturnable<Integer> cir) {
        if(extra_gauges$turn == null) return;
        cir.setReturnValue(currentInstruction == 0 ? extra_gauges$modifier : 0);
    }

    @Inject(method = "run", at = @At("TAIL"))
    private void run(int instructionIndex, CallbackInfo ci) {
        if(currentInstruction == -1) extra_gauges$turn = null;
    }

    @Inject(method = "onRedstoneUpdate", at = @At("HEAD"), cancellable = true)
    private void onRedstoneUpdate(boolean isPowered, boolean isRunning, CallbackInfo ci) {
        if(extra_gauges$gaugeControlled()) ci.cancel();
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        compound.putInt("extra_gauges$angle", extra_gauges$angle);
        compound.putInt("extra_gauges$target", extra_gauges$target);
        if(extra_gauges$turn == null) return;
        compound.put("extra_gauges$turn", Instruction.serializeAll(List.of(extra_gauges$turn)));
        compound.putInt("extra_gauges$modifier", extra_gauges$modifier);
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        extra_gauges$angle = compound.getInt("extra_gauges$angle");
        extra_gauges$target = compound.getInt("extra_gauges$target");
        extra_gauges$modifier = compound.getInt("extra_gauges$modifier");
        extra_gauges$turn = compound.contains("extra_gauges$turn")
                ? Instruction.deserializeAll(compound.getList("extra_gauges$turn", 10)).getFirst()
                : null;
    }
}
