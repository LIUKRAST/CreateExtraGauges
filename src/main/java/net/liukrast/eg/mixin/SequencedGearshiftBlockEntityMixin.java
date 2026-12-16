package net.liukrast.eg.mixin;

import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import com.simibubi.create.content.kinetics.transmission.sequencer.Instruction;
import com.simibubi.create.content.kinetics.transmission.sequencer.InstructionSpeedModifiers;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlockEntity;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencerInstructions;
import net.liukrast.eg.content.logistics.board.IntPanelBehaviour;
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
    @Shadow float currentInstructionProgress;
    @Shadow public abstract boolean isIdle();
    @Shadow public abstract void run(int instructionIndex);

    @Unique private Instruction extra_gauges$turn;
    @Unique private int extra_gauges$modifier;
    @Unique private int extra_gauges$angle;
    @Unique private int extra_gauges$amount;

    public SequencedGearshiftBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void tick(CallbackInfo ci) {
        if(level == null || level.isClientSide) return;
        Integer target = IntPanelBehaviour.attachedValue(level, worldPosition);
        if(target == null) {
            if(isIdle() && extra_gauges$angle != 0) {
                extra_gauges$angle = 0;
                setChanged();
            }
            return;
        }
        if(!isIdle() || getSpeed() == 0) return;
        int delta = target - extra_gauges$angle;
        if(delta == 0) return;
        extra_gauges$modifier = delta > 0 ? 1 : -1;
        extra_gauges$turn = new Instruction(SequencerInstructions.TURN_ANGLE,
                delta > 0 ? InstructionSpeedModifiers.FORWARD : InstructionSpeedModifiers.BACK, Math.abs(delta));
        extra_gauges$angle = target;
        extra_gauges$amount = Math.abs(delta);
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

    @Inject(method = "run", at = @At("HEAD"))
    private void stopEarly(int instructionIndex, CallbackInfo ci) {
        if(extra_gauges$turn == null || currentInstruction != 0 || instructionIndex == 1) return;
        int turned = Math.min(extra_gauges$amount, Math.round(currentInstructionProgress));
        extra_gauges$angle -= extra_gauges$modifier * (extra_gauges$amount - turned);
    }

    @Inject(method = "run", at = @At("TAIL"))
    private void run(int instructionIndex, CallbackInfo ci) {
        if(currentInstruction == -1) extra_gauges$turn = null;
    }

    @Inject(method = "onRedstoneUpdate", at = @At("HEAD"), cancellable = true)
    private void onRedstoneUpdate(boolean isPowered, boolean isRunning, CallbackInfo ci) {
        if(level != null && IntPanelBehaviour.attachedValue(level, worldPosition) != null) ci.cancel();
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        compound.putInt("extra_gauges$angle", extra_gauges$angle);
        if(extra_gauges$turn == null) return;
        compound.put("extra_gauges$turn", Instruction.serializeAll(List.of(extra_gauges$turn)));
        compound.putInt("extra_gauges$modifier", extra_gauges$modifier);
        compound.putInt("extra_gauges$amount", extra_gauges$amount);
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        extra_gauges$angle = compound.getInt("extra_gauges$angle");
        extra_gauges$modifier = compound.getInt("extra_gauges$modifier");
        extra_gauges$amount = compound.getInt("extra_gauges$amount");
        extra_gauges$turn = compound.contains("extra_gauges$turn")
                ? Instruction.deserializeAll(compound.getList("extra_gauges$turn", 10)).getFirst()
                : null;
    }
}
