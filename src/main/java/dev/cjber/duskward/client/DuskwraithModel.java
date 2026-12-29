package dev.cjber.duskward.client;

import dev.cjber.duskward.Duskward;
//? if >=1.21.11 {
/*import net.minecraft.client.model.EntityModel;
*///?} else {
import dev.cjber.duskward.entity.DuskwraithEntity;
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

/** The Duskwraith: a hooded head, a narrow body, long arms and a cloak that hangs to the ground. */
//? if >=1.21.11 {
/*public final class DuskwraithModel extends EntityModel<DuskwardMobRenderer.State> {
*///?} else {
public final class DuskwraithModel extends HierarchicalModel<DuskwraithEntity> {
  private final ModelPart root;
  //?}
  public static final ModelLayerLocation LAYER =
      new ModelLayerLocation(Duskward.id("duskwraith"), "main");

  private final ModelPart head;
  private final ModelPart rightArm;
  private final ModelPart leftArm;
  private final ModelPart cloak;

  public DuskwraithModel(ModelPart root) {
    //? if >=1.21.11 {
    /*super(root);
    *///?} else {
    this.root = root;
    //?}
    this.head = root.getChild("head");
    this.rightArm = root.getChild("right_arm");
    this.leftArm = root.getChild("left_arm");
    this.cloak = root.getChild("cloak");
  }

  public static LayerDefinition createBodyLayer() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition part = mesh.getRoot();
    part.addOrReplaceChild(
        "head",
        CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
        PartPose.ZERO);
    part.addOrReplaceChild(
        "body",
        CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 14.0F, 4.0F),
        PartPose.ZERO);
    part.addOrReplaceChild(
        "right_arm",
        CubeListBuilder.create().texOffs(32, 16).addBox(-3.0F, -1.0F, -1.5F, 3.0F, 14.0F, 3.0F),
        PartPose.offset(-4.0F, 2.0F, 0.0F));
    part.addOrReplaceChild(
        "left_arm",
        CubeListBuilder.create().texOffs(44, 16).addBox(0.0F, -1.0F, -1.5F, 3.0F, 14.0F, 3.0F),
        PartPose.offset(4.0F, 2.0F, 0.0F));
    part.addOrReplaceChild(
        "cloak",
        CubeListBuilder.create().texOffs(0, 36).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 10.0F, 6.0F),
        PartPose.offset(0.0F, 14.0F, 0.0F));
    return LayerDefinition.create(mesh, 64, 64);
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
      DuskwraithEntity entity,
      float limbSwing,
      float limbSwingAmount,
      float ageInTicks,
      float netHeadYaw,
      float headPitch) {
    boolean aggressive = entity.isAggressive();
    //?}
    head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
    head.xRot = headPitch * Mth.DEG_TO_RAD;
    float sway = Mth.sin(ageInTicks * 0.08F) * 0.05F;
    float raise = aggressive ? -1.4F : -0.15F;
    rightArm.xRot = raise + Mth.cos(limbSwing * 0.6662F) * 0.4F * limbSwingAmount + sway;
    leftArm.xRot = raise - Mth.cos(limbSwing * 0.6662F) * 0.4F * limbSwingAmount - sway;
    rightArm.zRot = 0.08F;
    leftArm.zRot = -0.08F;
    cloak.xRot = Mth.cos(limbSwing * 0.6662F) * 0.12F * limbSwingAmount + sway;
  }
}
