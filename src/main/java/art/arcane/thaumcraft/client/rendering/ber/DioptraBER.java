package art.arcane.thaumcraft.client.rendering.ber;

import art.arcane.thaumcraft.Thaumcraft;
import art.arcane.thaumcraft.client.rendering.RenderHelper;
import art.arcane.thaumcraft.util.Colour;
import art.arcane.thaumcraft.util.simple.SimpleBER;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import art.arcane.thaumcraft.blocks.DioptraBlock;
import art.arcane.thaumcraft.blocks.entities.DioptraBlockEntity;
import org.joml.*;

import java.awt.*;
import java.lang.Math;
import java.util.Map;
import java.util.function.Function;

public class DioptraBER extends SimpleBER<DioptraBlockEntity, DioptraBER.RenderState> {

    private static final int GRID_SIZE = DioptraBlockEntity.GRID_SIZE;
    private static final int SQUARE_COUNT = 12;
    private static final float SQUARE_LENGTH = 0.975F / 12;
    private static final float POINT_MAX_HEIGHT = 10F / 16;

    private static final Identifier SQUARE_TEXTURE = Thaumcraft.id("textures/block/dioptra_grid.png");
    private static final Identifier FRAME_TEXTURE = Thaumcraft.id("textures/block/dioptra_frame.png");

    public DioptraBER() {
        super(RenderState::new);
    }

    @Override
    protected void extractRenderState(DioptraBlockEntity blockEntity, RenderState state, float partialTicks, Vec3 cameraPosition) {
        state.isVisView = blockEntity.getBlockState().getValue(DioptraBlock.DISPLAY_VIS);
        state.colour = getColor(blockEntity.getLevel().getGameTime(), partialTicks, state.isVisView);
        state.pointHeight = new float[GRID_SIZE][GRID_SIZE];
        for(int x = 0; x < GRID_SIZE; x++)
            for(int z = 0; z < GRID_SIZE; z++) {
                //state.pointHeight[x][z] = 1.0F;
                state.pointHeight[x][z] = blockEntity.getFillData(x, z, state.isVisView);
            }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(.0125F + SQUARE_LENGTH / 2, 1.0125F, .0125F + SQUARE_LENGTH / 2);
        renderHeightMap(poseStack, submitNodeCollector, state);
        poseStack.popPose();

        renderSides(poseStack, submitNodeCollector, state);

        poseStack.pushPose();
        poseStack.translate(.5F, 1, .5F);
        renderFrame(poseStack, submitNodeCollector, state);
        poseStack.popPose();
    }

    private void renderHeightMap(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, RenderState state) {
        for(int x = 0; x < SQUARE_COUNT; x++) {
            for (int z = 0; z < SQUARE_COUNT; z++) {
                poseStack.pushPose();
                poseStack.translate(x * SQUARE_LENGTH, 0,  z * SQUARE_LENGTH);
                renderSquareFace(poseStack, submitNodeCollector, state,
                        state.pointHeight[x][z],
                        state.pointHeight[x + 1][z],
                        state.pointHeight[x][z + 1],
                        state.pointHeight[x + 1][z + 1]);
                poseStack.popPose();
            }
        }
    }

    private Map<Direction, Function<Integer, Vector4i>> BORDER_MAP = ImmutableMap.of(
            Direction.SOUTH, x -> new Vector4i(x, 0, x + 1, 0),
            Direction.EAST, x -> new Vector4i(SQUARE_COUNT, x, SQUARE_COUNT, x + 1),
            Direction.NORTH, x -> new Vector4i(SQUARE_COUNT - x, SQUARE_COUNT, SQUARE_COUNT - x - 1, SQUARE_COUNT),
            Direction.WEST, x -> new Vector4i(0, SQUARE_COUNT - x, 0, SQUARE_COUNT - x - 1));

    private void renderSides(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, RenderState state) {
        Direction.stream().skip(2).forEach(dir -> {
            poseStack.pushPose();
            poseStack.rotateAround(Axis.YP.rotationDegrees(dir.toYRot()), .5F, 0, .5F);
            poseStack.translate(.0125F + SQUARE_LENGTH / 2, 1.0125F, .0125F);
            for(int x = 0; x < SQUARE_COUNT; x++) {
                poseStack.pushPose();
                poseStack.translate(x * SQUARE_LENGTH, 0,  0);
                Vector4i pointPos = BORDER_MAP.get(dir).apply(x);
                renderSide(poseStack, submitNodeCollector, state, dir, state.pointHeight[pointPos.x][pointPos.y], state.pointHeight[pointPos.z][pointPos.w]);
                poseStack.popPose();
            }
            poseStack.popPose();
        });
    }

    private void renderSide(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, RenderState state, Direction side, float tl, float tr) {
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(SQUARE_TEXTURE), ((pose, buffer) ->{
            float offest = SQUARE_LENGTH / 2;
            Vec3 normal = side.getUnitVec3();
            buffer.addVertex(pose, -offest, POINT_MAX_HEIGHT * tl, 0).setColor(state.colour.argb32(true)).setUv(0, 1).setLight(LightCoordsUtil.FULL_BRIGHT).setOverlay(OverlayTexture.NO_OVERLAY).setNormal((float)normal.x(), (float)normal.y(), (float)normal.z());
            buffer.addVertex(pose, -offest, 0, 0).setColor(state.colour.argb32(0)).setUv(0, 0).setLight(0).setOverlay(OverlayTexture.NO_OVERLAY).setNormal((float)normal.x(), (float)normal.y(), (float)normal.z());
            buffer.addVertex(pose, offest, 0, 0).setColor(state.colour.argb32(0)).setUv(1, 0).setLight(0).setOverlay(OverlayTexture.NO_OVERLAY).setNormal((float)normal.x(), (float)normal.y(), (float)normal.z());
            buffer.addVertex(pose, offest, POINT_MAX_HEIGHT * tr, 0).setColor(state.colour.argb32(true)).setUv(1, 1).setLight(LightCoordsUtil.FULL_BRIGHT).setOverlay(OverlayTexture.NO_OVERLAY).setNormal((float)normal.x(), (float)normal.y(), (float)normal.z());
        }));
    }

    private void renderSquareFace(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, RenderState state, float bl, float br, float tl, float tr) {
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(SQUARE_TEXTURE), ((pose, buffer) ->{
            float offest = SQUARE_LENGTH / 2;
            buffer.addVertex(pose, -offest, POINT_MAX_HEIGHT * tl, offest).setColor(state.colour.argb32(true)).setUv(0, 1).setLight(LightCoordsUtil.FULL_BRIGHT).setOverlay(OverlayTexture.NO_OVERLAY).setNormal(0, -1, 0);
            buffer.addVertex(pose, -offest, POINT_MAX_HEIGHT * bl, -offest).setColor(state.colour.argb32(true)).setUv(0, 0).setLight(LightCoordsUtil.FULL_BRIGHT).setOverlay(OverlayTexture.NO_OVERLAY).setNormal(0, -1, 0);
            buffer.addVertex(pose, offest, POINT_MAX_HEIGHT * br, -offest).setColor(state.colour.argb32(true)).setUv(1, 0).setLight(LightCoordsUtil.FULL_BRIGHT).setOverlay(OverlayTexture.NO_OVERLAY).setNormal(0, -1, 0);
            buffer.addVertex(pose, offest, POINT_MAX_HEIGHT * tr, offest).setColor(state.colour.argb32(true)).setUv(1, 1).setLight(LightCoordsUtil.FULL_BRIGHT).setOverlay(OverlayTexture.NO_OVERLAY).setNormal(0, -1, 0);
        }));
    }

    private void renderFrame(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, RenderState state) {
        submitNodeCollector.submitCustomGeometry(poseStack,  RenderTypes.entityTranslucent(FRAME_TEXTURE), ((pose, buffer) -> {
            RenderHelper.drawFace(Direction.SOUTH, buffer, pose, new Vector3f(-.5F, 0, .5F), new Vector3f(.5F, 1, .5F), state.colour.argb32(true), new Vector4f(0, 0, 1, 1), true, LightCoordsUtil.FULL_BRIGHT, true, OverlayTexture.NO_OVERLAY);
            RenderHelper.drawFace(Direction.NORTH, buffer, pose, new Vector3f(-.5F, 0, -.5F), new Vector3f(.5F, 1, -.5F), state.colour.argb32(true), new Vector4f(0, 0, 1, 1), true, LightCoordsUtil.FULL_BRIGHT, true, OverlayTexture.NO_OVERLAY);
            RenderHelper.drawFace(Direction.WEST, buffer, pose, new Vector3f(.5F, 0, -.5F), new Vector3f(.5F, 1, .5F), state.colour.argb32(true), new Vector4f(0, 0, 1, 1), true, LightCoordsUtil.FULL_BRIGHT, true, OverlayTexture.NO_OVERLAY);
            RenderHelper.drawFace(Direction.EAST, buffer, pose, new Vector3f(-.5F, 0, -.5F), new Vector3f(-.5F, 1, .5F), state.colour.argb32(true), new Vector4f(0, 0, 1, 1), true, LightCoordsUtil.FULL_BRIGHT, true, OverlayTexture.NO_OVERLAY);
        }));
    }

    private Colour getColor(long gameTime, float delta, boolean isVisView) {
        float time = gameTime + delta;

        float red = (float)Math.sin(time / 12) * .05F + .85F;
        float green = (float)Math.sin(time / 11) * .05F + (isVisView ? .9F : .45F);
        float blue = (float)Math.sin(time / 10) * .05F + .95F;
        return Colour.fromARGB(.9F, red * .8F, Math.clamp(green, 0, 1F), blue);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    public static final class RenderState extends BlockEntityRenderState {
        private float[][] pointHeight;
        private boolean isVisView;
        private Colour colour;
    }
}
