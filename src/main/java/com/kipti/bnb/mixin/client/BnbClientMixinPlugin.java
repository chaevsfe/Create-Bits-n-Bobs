package com.kipti.bnb.mixin.client;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class BnbClientMixinPlugin implements IMixinConfigPlugin {

    private static final String ENCASED_PACKAGE = "com/zurrtum/create/client/content/kinetics/simpleRelays/encased/";
    private static final String CHAIN_COGWHEEL_VISUAL = "com/hlysine/create_connected/content/chaincogwheel/ChainCogwheelVisual.class";

    private static final String CONTRAPTION_RENDERER = "com/zurrtum/create/client/content/contraptions/render/ContraptionEntityRenderer";
    private static final String CONTRAPTION_STATE = "L" + CONTRAPTION_RENDERER + "$AbstractContraptionState;";
    public static final String CONTRAPTION_EXTRACT = "extractRenderState(Lcom/zurrtum/create/content/contraptions/AbstractContraptionEntity;" + CONTRAPTION_STATE + "F)V";
    public static final String CONTRAPTION_SUBMIT = "submit(" + CONTRAPTION_STATE + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V";
    public static final String CONTRAPTION_BLOCK_ENTITIES = "Lcom/zurrtum/create/client/foundation/render/BlockEntityRenderHelper;getBlockEntitiesRenderState(ZLjava/util/List;Ljava/util/BitSet;Ljava/util/BitSet;Lcom/zurrtum/create/client/foundation/virtualWorld/VirtualRenderWorld;Lnet/minecraft/world/level/Level;Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lorg/joml/Matrix4f;Lnet/minecraft/world/phys/Vec3;F)Lcom/zurrtum/create/client/foundation/render/BlockEntityRenderHelper$BlockEntityListRenderState;";

    private static final String PONDER_SECTION = "com/zurrtum/create/client/ponder/foundation/element/WorldSectionElementImpl";
    private static final List<String> PONDER_ARGUMENTS = List.of(
            "Lcom/zurrtum/create/client/ponder/api/level/PonderLevel;",
            "Lcom/mojang/blaze3d/vertex/PoseStack;",
            "Lnet/minecraft/client/renderer/SubmitNodeCollector;");

    private static final Logger LOGGER = LoggerFactory.getLogger("bits_n_bobs");

    @Override
    public void onLoad(final String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(final String targetClassName, final String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(final Set<String> myTargets, final Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        final List<String> mixins = new ArrayList<>();
        if (classExists("EncasedSmallCogVisual") && classExists("EncasedLargeCogVisual"))
            mixins.add("cogwheel_material.EncasedSplitCogVisualMaterialMixin");
        else if (classExists("EncasedCogVisual"))
            mixins.add("cogwheel_material.EncasedCogVisualMaterialMixin");
        if (resourceExists(CHAIN_COGWHEEL_VISUAL))
            mixins.add("cogwheel_material.ChainCogwheelVisualMaterialMixin");
        if (hasContraptionHooks())
            mixins.add("cogwheel_chain.ContraptionEntityRendererMixin");
        else
            LOGGER.warn("This Create Fly build renders contraptions differently, cogwheel chains on moving contraptions stay invisible");
        if (hasPonderHooks())
            mixins.add("cogwheel_chain.WorldSectionElementMixin");
        else
            LOGGER.warn("This Create Fly build renders Ponder scenes differently, cogwheel chains in them stay invisible");
        return mixins;
    }

    private static boolean hasContraptionHooks() {
        final ClassNode renderer = readClass(CONTRAPTION_RENDERER);
        return renderer != null
                && findMethod(renderer, CONTRAPTION_SUBMIT) != null
                && calls(findMethod(renderer, CONTRAPTION_EXTRACT), CONTRAPTION_BLOCK_ENTITIES);
    }

    private static boolean hasPonderHooks() {
        final ClassNode section = readClass(PONDER_SECTION);
        return section != null
                && section.fields.stream().anyMatch(field ->
                        field.name.equals("renderedBlockEntities") && field.desc.equals("Ljava/util/List;"))
                && section.methods.stream().anyMatch(method ->
                        method.name.equals("renderBlockEntities") && PONDER_ARGUMENTS.stream().allMatch(method.desc::contains));
    }

    private static MethodNode findMethod(final ClassNode owner, final String signature) {
        for (final MethodNode method : owner.methods) {
            if (signature.equals(method.name + method.desc))
                return method;
        }
        return null;
    }

    private static boolean calls(final MethodNode method, final String target) {
        if (method == null)
            return false;
        for (final AbstractInsnNode instruction : method.instructions) {
            if (instruction instanceof final MethodInsnNode call
                    && target.equals("L" + call.owner + ";" + call.name + call.desc))
                return true;
        }
        return false;
    }

    private static ClassNode readClass(final String name) {
        try (final InputStream stream = BnbClientMixinPlugin.class.getClassLoader().getResourceAsStream(name + ".class")) {
            if (stream == null)
                return null;
            final ClassNode node = new ClassNode();
            new ClassReader(stream).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            return node;
        } catch (final IOException e) {
            return null;
        }
    }

    private static boolean classExists(final String simpleName) {
        return resourceExists(ENCASED_PACKAGE + simpleName + ".class");
    }

    private static boolean resourceExists(final String path) {
        return BnbClientMixinPlugin.class.getClassLoader().getResource(path) != null;
    }

    @Override
    public void preApply(final String targetClassName, final ClassNode targetClass, final String mixinClassName, final IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(final String targetClassName, final ClassNode targetClass, final String mixinClassName, final IMixinInfo mixinInfo) {
    }

}
