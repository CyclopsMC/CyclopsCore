package org.cyclops.cyclopscore.client.particle;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import org.cyclops.cyclopscore.Reference;
import javax.annotation.Nullable;

import java.util.Locale;

/**
 * A blurred static fading particle with any possible color.
 * @author rubensworks
 *
 */
public class ParticleBlur extends SingleQuadParticle {

    public static final SingleQuadParticle.Layer LAYER = new SingleQuadParticle.Layer(true, TextureAtlas.LOCATION_PARTICLES, ParticleBlur::getRenderPipeline);

    private static final int MAX_VIEW_DISTANCE = 30;

    protected float originalScale;
    protected float scaleLife;

    public ParticleBlur(ParticleBlurData data, ClientLevel world, double x, double y, double z,
                        double motionX, double motionY, double motionZ, TextureAtlasSprite sprite) {
        super(world, x, y, z, motionX, motionY, motionZ, sprite);
        this.xd = motionX;
        this.yd = motionY;
        this.zd = motionZ;

        this.rCol = data.getRed();
        this.gCol = data.getGreen();
        this.bCol = data.getBlue();
        this.alpha = 0.9F;
        this.gravity = 0;

        this.originalScale = (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F * data.getScale();
        this.lifetime = (int) ((random.nextFloat() * 0.33F + 0.66F) * data.getAgeMultiplier());
        this.setSize(0.01F, 0.01F);

        this.xo = x;
        this.yo = y;
        this.zo = z;

        this.scaleLife = (float) (lifetime / 2.5);

        validateDistance();
    }

    private void validateDistance() {
        LivingEntity renderentity = Minecraft.getInstance().player;
        int visibleDistance = MAX_VIEW_DISTANCE;

        if(Minecraft.getInstance().options.graphicsPreset().get().ordinal() == 0) {
            visibleDistance = visibleDistance / 2;
        }

        if(renderentity == null
                || renderentity.distanceToSqr(x, y, z) > visibleDistance * visibleDistance) {
            lifetime = 0;
        }
    }

    // Modified from RenderPipelines#particle, using a blur shader and additive blending when OIT is disabled.
    public static RenderPipeline getRenderPipeline(@Nullable OitStage stage) {
        return RenderPipelines.dynamicPipeline(stage, Reference.MOD_ID + ":particle_blur", oitStage -> {
            RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                    .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                    .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                    .withBindGroupLayout(BindGroupLayouts.FOG)
                    .withVertexShader("core/particle")
                    .withFragmentShader(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "core/particle_blur"))
                    .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                    .withVertexBinding(0, DefaultVertexFormat.PARTICLE)
                    .withPrimitiveTopology(PrimitiveTopology.QUADS);
            String prefix = "";
            if (oitStage == null) {
                builder.withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE)))
                        .withDepthStencilState(DepthStencilState.DEFAULT)
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER2);
            } else {
                prefix = "oit_" + oitStage.name().toLowerCase(Locale.ROOT) + "_";
                builder.withShaderDefine("OIT_ADDITIVE");
                switch (oitStage) {
                    case DEPTH_BOUNDS -> builder.withSnippet(RenderPipelines.OIT_DEPTH_BOUNDS_SNIPPET);
                    case TRANSMITTANCE -> builder.withSnippet(RenderPipelines.OIT_TRANSMITTANCE_SNIPPET);
                    case ACCUMULATE -> builder.withSnippet(RenderPipelines.OIT_ACCUMULATE_SNIPPET)
                            .withBindGroupLayout(BindGroupLayouts.SAMPLER2);
                }
            }
            return builder
                    .withLocation(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "pipeline/" + prefix + "translucent_particle_blur"))
                    .build();
        });
    }

    @Override
    protected Layer getLayer() {
        return LAYER;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;

        if (age++ >= lifetime) {
            remove();
        }

        yd -= 0.04D * gravity;
        x += xd;
        y += yd;
        z += zd;
        xd *= 0.98000001907348633D;
        yd *= 0.98000001907348633D;
        zd *= 0.98000001907348633D;
    }

    @Override
    protected int getLightCoords(float partialTicks) {
        return 0xF000F0;
    }

    /**
     * Set the gravity for this particle.
     * @param particleGravity The new gravity
     */
    public void setGravity(float particleGravity) {
        this.gravity = particleGravity;
    }

    @Override
    public float getQuadSize(float p_217561_1_) {
        float agescale = age / this.scaleLife;
        if (agescale > 1F) {
            agescale = 2 - agescale;
        }
        quadSize = originalScale * agescale * 0.5F;
        return quadSize;
    }

    // UVs are inset by half a texel, to avoid sampling neighbouring atlas texels at the particle's edges.
    @Override
    protected float getU0() {
        return this.sprite.getU(0.5F / this.sprite.contents().width());
    }

    @Override
    protected float getU1() {
        return this.sprite.getU(1F - 0.5F / this.sprite.contents().width());
    }

    @Override
    protected float getV0() {
        return this.sprite.getV(0.5F / this.sprite.contents().height());
    }

    @Override
    protected float getV1() {
        return this.sprite.getV(1F - 0.5F / this.sprite.contents().height());
    }
}
