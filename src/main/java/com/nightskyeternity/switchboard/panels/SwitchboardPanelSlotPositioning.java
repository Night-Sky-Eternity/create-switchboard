/*
 * Portions of this file are copied from Create (https://github.com/Creators-of-Create/Create),
 * from the class FactoryPanelSlotPositioning, and modified.
 *
 * MIT License
 *
 * Copyright (c) The Create Team / The Creators of Create
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package com.nightskyeternity.switchboard.panels;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;

import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SwitchboardPanelSlotPositioning extends ValueBoxTransform {

    public PanelSlot slot;

    public SwitchboardPanelSlotPositioning(PanelSlot slot) {
        this.slot = slot;
    }

    public static Vec3 getCenterOfSlot(BlockState state, PanelSlot slot) {
        Vec3 vec = new Vec3(.25 + slot.xOffset * .5, 1.5 / 16f, .25 + slot.yOffset * .5);
        vec = VecHelper.rotateCentered(vec, 180, Axis.Y);
        vec = VecHelper.rotateCentered(vec, Mth.RAD_TO_DEG * FactoryPanelBlock.getXRot(state) + 90, Axis.X);
        vec = VecHelper.rotateCentered(vec, Mth.RAD_TO_DEG * FactoryPanelBlock.getYRot(state), Axis.Y);
        return vec;
    }

    public static AABB getBoxOfSlot(BlockState state, PanelSlot slot) {
        float xRot = Mth.RAD_TO_DEG * FactoryPanelBlock.getXRot(state) + 90;
        float yRot = Mth.RAD_TO_DEG * FactoryPanelBlock.getYRot(state);
        Direction connectedDirection = FactoryPanelBlock.connectedDirection(state);
        Vec3 inflateAxes = VecHelper.axisAlingedPlaneOf(connectedDirection);

        Vec3 vec = new Vec3(.25 + slot.xOffset * .5, 1 / 16f, .25 + slot.yOffset * .5);
        vec = VecHelper.rotateCentered(vec, 180, Axis.Y);
        vec = VecHelper.rotateCentered(vec, xRot, Axis.X);
        vec = VecHelper.rotateCentered(vec, yRot, Axis.Y);

        return new AABB(vec, vec).inflate(1 / 16f)
                .inflate(inflateAxes.x * 3 / 16f, inflateAxes.y * 3 / 16f, inflateAxes.z * 3 / 16f);
    }

    @Override
    public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
        return getCenterOfSlot(state, slot);
    }

    @Override
    public boolean testHit(LevelAccessor level, BlockPos pos, BlockState state, Vec3 localHit) {
        Vec3 offset = getLocalOffset(level, pos, state);
        if (offset == null) return false;
        return localHit.distanceTo(offset) < scale / 2;
    }

    @Override
    public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
        TransformStack.of(ms).rotate(FactoryPanelBlock.getYRot(state) + Mth.PI, Direction.UP).rotate(-FactoryPanelBlock.getXRot(state), Direction.EAST);
    }

}
