package dev.cjber.duskward.client;

import dev.cjber.duskward.Duskward;
//? if >=1.21.11 {
/*import net.minecraft.client.model.EntityModel;
*///?} else {
import dev.cjber.duskward.entity.GloamhoundEntity;
import net.minecraft.client.model.HierarchicalModel;
//?}
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * The Gloamhound: a low, long body, a narrow snout, upright ears, a spined back and a high tail.
 */
//? if >=1.21.11 {
/*public final class GloamhoundModel extends EntityModel<DuskwardMobRenderer.State> {
*///?} else {
public final class GloamhoundModel extends HierarchicalModel<GloamhoundEntity> {
  private final ModelPart root;
  //?}
  public static final ModelLayerLocation LAYER =
      new ModelLayerLocation(Duskward.id("gloamhound"), "main");

  private final ModelPart head;
  private final ModelPart tail;
  private final ModelPart frontRight;
  private final ModelPart frontLeft;
  private final ModelPart hindRight;
  private final ModelPart hindLeft;

  public GloamhoundModel(ModelPart root) {
    //? if >=1.21.11 {
    /*super(root);
    *///?} else {
    this.root = root;
    //?}
    this.head = root.getChild("head");
    this.tail = root.getChild("tail");
    this.frontRight = root.getChild("front_right");
    this.frontLeft = root.getChild("front_left");
    this.hindRight = root.getChild("hind_right");
    this.hindLeft = root.getChild("hind_left");
  }

  public static LayerDefinition createBodyLayer() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition part = mesh.getRoot();
    PartDefinition head =
        part.addOrReplaceChild(
            "head",
            CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 5.0F, 5.0F),
            PartPose.offset(0.0F, 13.0F, -6.0F));
    head.addOrReplaceChild(
        "snout",
        CubeListBuilder.create().texOffs(24, 0).addBox(-1.5F, 0.0F, -9.0F, 3.0F, 2.0F, 4.0F),
        PartPose.ZERO);
    head.addOrReplaceChild(
        "right_ear",
        CubeListBuilder.create().texOffs(40, 0).addBox(-3.0F, -6.0F, -2.0F, 2.0F, 3.0F, 1.0F),
        PartPose.ZERO);
    head.addOrReplaceChild(
        "left_ear",
        CubeListBuilder.create().texOffs(46, 0).addBox(1.0F, -6.0F, -2.0F, 2.0F, 3.0F, 1.0F),
        PartPose.ZERO);
    PartDefinition body =
        part.addOrReplaceChild(
            "body",
            CubeListBuilder.create().texOffs(0, 10).addBox(-3.0F, -3.0F, -6.0F, 6.0F, 6.0F, 12.0F),
            PartPose.offset(0.0F, 15.0F, 0.0F));
    body.addOrReplaceChild(
        "crest",
        CubeListBuilder.create().texOffs(0, 30).addBox(-1.0F, -6.0F, -4.0F, 2.0F, 3.0F, 8.0F),
        PartPose.ZERO);
    part.addOrReplaceChild(
        "tail",
        CubeListBuilder.create().texOffs(48, 18).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 6.0F),
        PartPose.offset(0.0F, 13.0F, 6.0F));
    addLeg(part, "front_right", 40, 10, -2.0F, -4.0F);
    addLeg(part, "front_left", 48, 10, 2.0F, -4.0F);
    addLeg(part, "hind_right", 56, 10, -2.0F, 5.0F);
    addLeg(part, "hind_left", 40, 18, 2.0F, 5.0F);
    return LayerDefinition.create(mesh, 64, 64);
  }

  private static void addLeg(PartDefinition part, String name, int u, int v, float x, float z) {
    part.addOrReplaceChild(
        name,
        CubeListBuilder.create().texOffs(u, v).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
        PartPose.offset(x, 18.0F, z));
  }

  //? if >=1.21.11 {
  /*@Override
  public void setupAnim(DuskwardMobRenderer.State state) {
    super.setupAnim(state);
    float limbSwing = state.walkAnimationPos;
    float limbSwingAmount = state.walkAnimationSpeed;
    float ageInTicks = state.ageInTicks;
    float netHeadYaw = state.yRot;
    float headPitch = state.xRot;
    boolean aggressive = state.aggressive;
  *///?} else {
  @Override
  public ModelPart root() {
    return root;
  }

  @Override
  public void setupAnim(
      GloamhoundEntity entity,
      float limbSwing,
      float limbSwingAmount,
      float ageInTicks,
      float netHeadYaw,
      float headPitch) {
    boolean aggressive = entity.isAggressive();
    //?}
    head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
    head.xRot = headPitch * Mth.DEG_TO_RAD;
    float stride = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    frontRight.xRot = stride;
    hindLeft.xRot = stride;
    frontLeft.xRot = -stride;
    hindRight.xRot = -stride;
    tail.xRot = aggressive ? 0.9F : 0.5F;
    tail.yRot = Mth.sin(ageInTicks * 0.3F) * 0.15F;
  }
}
