package br.lucas.jadetransmutavel;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerTickEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.item.crafting.Ingredient;
import org.lwjgl.glfw.GLFW;

@Mod(JadeTransmutavel.MODID)
public final class JadeTransmutavel {
    public static final String MODID="jadetransmutavel";
    public static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,MODID);

    public static final net.neoforged.neoforge.registries.DeferredBlock<RotatedPillarBlock> MOON_LOG =
        BLOCKS.register("moon_log",()->new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG).strength(2.8F).lightLevel(s->3)));
    public static final net.neoforged.neoforge.registries.DeferredBlock<LeavesBlock> MOON_LEAVES =
        BLOCKS.register("moon_leaves",()->new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.AZALEA_LEAVES).strength(0.25F).randomTicks().noOcclusion().lightLevel(s->8)));
    public static final net.neoforged.neoforge.registries.DeferredBlock<Block> MOONSHROOM =
        BLOCKS.register("moonshroom",()->new MushroomBlock(ResourceKey.create(Registries.CONFIGURED_FEATURE,ResourceLocation.fromNamespaceAndPath("minecraft","huge_brown_mushroom")),BlockBehaviour.Properties.ofFullCopy(Blocks.BROWN_MUSHROOM).lightLevel(s->11)));
    public static final net.neoforged.neoforge.registries.DeferredBlock<Block> GREEN_JADE_ORE =
        BLOCKS.register("green_jade_ore",()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_EMERALD_ORE).strength(4.5F).requiresCorrectToolForDrops().lightLevel(s->3)));

    public static final net.neoforged.neoforge.registries.DeferredItem<Item> GREEN_JADE=ITEMS.registerSimpleItem("green_jade");
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> MOON_SAP=ITEMS.registerSimpleItem("moon_sap");
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> MOON_LOG_ITEM=ITEMS.register("moon_log",()->new BlockItem(MOON_LOG.get(),new Item.Properties()));
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> MOON_LEAVES_ITEM=ITEMS.register("moon_leaves",()->new BlockItem(MOON_LEAVES.get(),new Item.Properties()));
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> MOONSHROOM_ITEM=ITEMS.register("moonshroom",()->new BlockItem(MOONSHROOM.get(),new Item.Properties()));
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> GREEN_JADE_ORE_ITEM=ITEMS.register("green_jade_ore",()->new BlockItem(GREEN_JADE_ORE.get(),new Item.Properties()));
    public static final net.neoforged.neoforge.registries.DeferredItem<TransmutableItem> TRANSMUTABLE_HEART=
        ITEMS.register("transmutable_heart",()->new TransmutableItem(new Item.Properties().stacksTo(1)));

    public JadeTransmutavel(IEventBus bus) {
        BLOCKS.register(bus); ITEMS.register(bus); TABS.register(bus);
        TABS.register("jade_tab",()->CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.jadetransmutavel"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(()->TRANSMUTABLE_HEART.get().getDefaultInstance())
            .displayItems((p,o)->{o.accept(TRANSMUTABLE_HEART.get());o.accept(GREEN_JADE.get());o.accept(MOON_SAP.get());o.accept(MOON_LOG_ITEM.get());o.accept(MOON_LEAVES_ITEM.get());o.accept(MOONSHROOM_ITEM.get());o.accept(GREEN_JADE_ORE_ITEM.get());}).build());
        bus.addListener(JadeNetwork::register);
        NeoForge.EVENT_BUS.register(new JadeEvents());
    }

    public static final class TransmutableItem extends Item {
        public static final String LEVEL="JadeLevel",FORM="JadeForm",KILLS="JadeKills";
        public static final String[] FORMS={"sword","scythe","pickaxe","axe","shovel","bow","trident","spear","wings","hoverboard","shield"};
        private static final String[] LEVEL_NAMES={"Madeira Lunar","Pedra","Cobre","Ferro","Ouro","Diamante","Netherite"};
        public TransmutableItem(Properties p){super(p);}
        private static CompoundTag tag(ItemStack s){return s.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();}
        private static void save(ItemStack s,CompoundTag t){s.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,CustomData.of(t));}
        public static int level(ItemStack s){return Math.max(0,Math.min(6,tag(s).getInt(LEVEL)));}
        public static int kills(ItemStack s){return Math.max(0,tag(s).getInt(KILLS));}
        public static String form(ItemStack s){String f=tag(s).getString(FORM);for(String a:FORMS)if(a.equals(f))return f;return "sword";}
        public static void setForm(ItemStack s,String f,Player p){CompoundTag t=tag(s);t.putString(FORM,f);save(s,t);refresh(s,p);p.displayClientMessage(Component.translatable("message.jadetransmutavel.form",Component.translatable("form.jadetransmutavel."+f)),true);}
        public static void cycle(ItemStack s,Player p){int i=0;for(int n=0;n<FORMS.length;n++)if(FORMS[n].equals(form(s)))i=n;setForm(s,FORMS[(i+1)%FORMS.length],p);}
        public static void setLevel(ItemStack s,int l,Player p){CompoundTag t=tag(s);t.putInt(LEVEL,Math.max(0,Math.min(6,l)));save(s,t);refresh(s,p);}
        public static void copyProgress(ItemStack from,ItemStack to,Player p){to.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,CustomData.of(tag(from)));refresh(to,p);}
        public static void recordKill(ItemStack s,Player p){CompoundTag t=tag(s);t.putInt(KILLS,Math.min(1000,t.getInt(KILLS)+1));save(s,t);refresh(s,p);}
        public static void refresh(ItemStack s,Player p){
            int l=level(s),k=kills(s);String f=form(s);
            int model=1;for(int i=0;i<FORMS.length;i++)if(FORMS[i].equals(f)){model=i+1;break;}
            s.set(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA,new net.minecraft.world.item.component.CustomModelData(model));
            float damage=switch(f){case "scythe"->6F;case "axe"->7F;case "trident","spear"->7.5F;case "bow"->2F;case "pickaxe"->3F;case "shovel"->2.5F;default->5F;}+l*1.45F;
            float speed=-2.4F+Math.min(k,60)*0.04F;
            s.set(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS,ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,new AttributeModifier(ResourceLocation.fromNamespaceAndPath(MODID,"jade_damage"),damage,AttributeModifier.Operation.ADD_VALUE),EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,new AttributeModifier(ResourceLocation.fromNamespaceAndPath(MODID,"jade_speed"),speed,AttributeModifier.Operation.ADD_VALUE),EquipmentSlotGroup.MAINHAND).build());
            if(p==null)return;
            HolderLookup.RegistryLookup<Block> lookup=p.level().registryAccess().lookupOrThrow(Registries.BLOCK);
            List<Tool.Rule> rules=new ArrayList<>();float mining=2.5F+l*1.15F;
            if(f.equals("pickaxe"))rules.add(Tool.Rule.minesAndDrops(lookup.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE),mining));
            else if(f.equals("axe"))rules.add(Tool.Rule.minesAndDrops(lookup.getOrThrow(BlockTags.MINEABLE_WITH_AXE),mining));
            else if(f.equals("shovel"))rules.add(Tool.Rule.minesAndDrops(lookup.getOrThrow(BlockTags.MINEABLE_WITH_SHOVEL),mining));
            if(rules.isEmpty())s.remove(net.minecraft.core.component.DataComponents.TOOL);
            else s.set(net.minecraft.core.component.DataComponents.TOOL,new Tool(rules,1F,1));
        }
        public static boolean tierOk(ItemStack s,BlockState b){int l=level(s);return !(b.is(BlockTags.NEEDS_STONE_TOOL)&&l<1)&&!(b.is(BlockTags.NEEDS_IRON_TOOL)&&l<3)&&!(b.is(BlockTags.NEEDS_DIAMOND_TOOL)&&l<5);}
        @Override public String getDescriptionId(ItemStack s){return "item.jadetransmutavel.transmutable_heart."+form(s);}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> t,TooltipFlag f){
            int l=level(s);t.add(Component.translatable("tooltip.jadetransmutavel.level",l+1,7,LEVEL_NAMES[l]));
            t.add(Component.translatable("tooltip.jadetransmutavel.form",Component.translatable("form.jadetransmutavel."+form(s))));
            t.add(Component.translatable("tooltip.jadetransmutavel.kills",kills(s)));
            if(l==6){t.add(Component.translatable("tooltip.jadetransmutavel.lifesteal"));t.add(Component.translatable("tooltip.jadetransmutavel.killspeed"));}
            t.add(Component.translatable("tooltip.jadetransmutavel.controls"));super.appendHoverText(s,c,t,f);
        }
        @Override public InteractionResult useOn(net.minecraft.world.item.context.UseOnContext c){
            Player p=c.getPlayer();if(p!=null&&p.isShiftKeyDown()){if(!c.getLevel().isClientSide)cycle(c.getItemInHand(),p);return InteractionResult.sidedSuccess(c.getLevel().isClientSide);}return InteractionResult.PASS;
        }
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player p,InteractionHand hand){
            ItemStack s=p.getItemInHand(hand);if(p.isShiftKeyDown()){if(!level.isClientSide)cycle(s,p);return InteractionResultHolder.sidedSuccess(s,level.isClientSide);}
            if(level.isClientSide)return InteractionResultHolder.success(s);
            String f=form(s);
            switch(f){
                case "shield"->{p.startUsingItem(hand);return InteractionResultHolder.consume(s);}
                case "bow","trident","spear"->{
                    boolean creative=p.getAbilities().instabuild;
                    if(f.equals("bow")&&!creative&&!p.getInventory().contains(new ItemStack(Items.ARROW))){p.displayClientMessage(Component.translatable("message.jadetransmutavel.need_arrow"),true);return InteractionResultHolder.fail(s);}
                    ItemStack ammo=f.equals("bow")?new ItemStack(Items.ARROW):ItemStack.EMPTY;
                    Arrow arrow=new Arrow(level,p,ammo,s);arrow.shootFromRotation(p,p.getXRot(),p.getYRot(),0F,f.equals("bow")?3F:2.65F,1F);level.addFreshEntity(arrow);
                    if(f.equals("bow")&&!creative)p.getInventory().removeItem(new ItemStack(Items.ARROW),1);
                    p.getCooldowns().addCooldown(this,8);return InteractionResultHolder.consume(s);
                }
                case "wings"->{p.displayClientMessage(Component.translatable("message.jadetransmutavel.double_jump"),true);return InteractionResultHolder.success(s);}
                case "hoverboard"->{Vec3 v=p.getLookAngle(),m=p.getDeltaMovement();p.setDeltaMovement(v.x*1.55D,Math.max(0.18D,m.y+0.08D),v.z*1.55D);p.hurtMarked=true;p.getCooldowns().addCooldown(this,12);return InteractionResultHolder.consume(s);}
                default->{p.displayClientMessage(Component.translatable("message.jadetransmutavel.use_form",Component.translatable("form.jadetransmutavel."+f)),true);return InteractionResultHolder.success(s);}
            }
        }
        @Override public int getUseDuration(ItemStack s,LivingEntity e){return form(s).equals("shield")?72000:0;}
        @Override public UseAnim getUseAnimation(ItemStack s){return form(s).equals("shield")?UseAnim.BLOCK:UseAnim.NONE;}
        @Override public boolean hurtEnemy(ItemStack s,LivingEntity target,LivingEntity attacker){if(level(s)>=6)attacker.heal(2F);if(attacker instanceof Player p)refresh(s,p);return true;}
    }

    public static final class JadeEvents {
        @SubscribeEvent public void leftClick(PlayerInteractEvent.LeftClickBlock e){
            if(e.getAction()!=PlayerInteractEvent.LeftClickBlock.Action.START||e.getLevel().isClientSide)return;
            Player p=e.getEntity();ItemStack s=p.getMainHandItem();if(!(s.getItem() instanceof TransmutableItem))return;
            BlockState b=e.getLevel().getBlockState(e.getPos());String f=null;
            if(b.is(BlockTags.MINEABLE_WITH_PICKAXE))f="pickaxe";else if(b.is(BlockTags.MINEABLE_WITH_AXE))f="axe";else if(b.is(BlockTags.MINEABLE_WITH_SHOVEL))f="shovel";
            if(f!=null&&!f.equals(TransmutableItem.form(s)))TransmutableItem.setForm(s,f,p);
        }
        @SubscribeEvent public void breakBlock(BlockEvent.BreakEvent e){
            Player p=e.getPlayer();ItemStack s=p.getMainHandItem();if(!(s.getItem() instanceof TransmutableItem))return;
            String f=TransmutableItem.form(s);
            boolean valid=(f.equals("pickaxe")&&e.getState().is(BlockTags.MINEABLE_WITH_PICKAXE))||(f.equals("axe")&&e.getState().is(BlockTags.MINEABLE_WITH_AXE))||(f.equals("shovel")&&e.getState().is(BlockTags.MINEABLE_WITH_SHOVEL));
            if(valid&&!TransmutableItem.tierOk(s,e.getState())){e.setCanceled(true);if(!p.level().isClientSide)p.displayClientMessage(Component.translatable("message.jadetransmutavel.tier_too_low"),true);}
        }
        @SubscribeEvent public void death(LivingDeathEvent e){
            Entity a=e.getSource().getEntity();if(!(a instanceof Player p))return;ItemStack s=p.getMainHandItem();
            if(s.getItem() instanceof TransmutableItem&&TransmutableItem.level(s)>=6){TransmutableItem.recordKill(s,p);p.displayClientMessage(Component.translatable("message.jadetransmutavel.kill_bonus",TransmutableItem.kills(s)),true);}
        }
        @SubscribeEvent public void fall(LivingFallEvent e){
            if(e.getEntity() instanceof Player p&&p.isFallFlying()){ItemStack s=p.getMainHandItem();if(s.getItem() instanceof TransmutableItem&&TransmutableItem.form(s).equals("wings"))e.setCanceled(true);}
        }
        @SubscribeEvent public void tick(PlayerTickEvent.Post e){
            Player p=e.getEntity();if(p.level().isClientSide)return;ItemStack s=p.getMainHandItem();if(!(s.getItem() instanceof TransmutableItem))return;
            String f=TransmutableItem.form(s);
            if(f.equals("wings")&&p.isFallFlying()){Vec3 v=p.getDeltaMovement();p.setDeltaMovement(v.x*1.015D,Math.max(v.y,-0.22D),v.z*1.015D);p.hurtMarked=true;}
            else if(f.equals("hoverboard")&&p.isSprinting()&&!p.onGround()){Vec3 l=p.getLookAngle(),v=p.getDeltaMovement();p.setDeltaMovement(l.x*0.95D,Math.max(-0.15D,v.y),l.z*0.95D);p.hurtMarked=true;}
        }
        @SubscribeEvent public void crafted(PlayerEvent.ItemCraftedEvent e){
            ItemStack result=e.getCrafting();if(!result.is(TRANSMUTABLE_HEART.get()))return;Container grid=e.getInventory();if(grid.getContainerSize()<9)return;
            Player p=e.getEntity();ItemStack center=grid.getItem(4);
            if(center.is(GREEN_JADE.get())){TransmutableItem.setLevel(result,0,p);TransmutableItem.setForm(result,"sword",p);return;}
            if(!center.is(TRANSMUTABLE_HEART.get()))return;TransmutableItem.copyProgress(center,result,p);int next=-1;
            for(int i:new int[]{0,2,6,8}){ItemStack m=grid.getItem(i);if(m.is(Items.STONE))next=1;else if(m.is(Items.COPPER_INGOT))next=2;else if(m.is(Items.IRON_INGOT))next=3;else if(m.is(Items.GOLD_INGOT))next=4;else if(m.is(Items.DIAMOND))next=5;else if(m.is(Items.NETHERITE_INGOT))next=6;}
            if(next==TransmutableItem.level(center)+1){TransmutableItem.setLevel(result,next,p);p.displayClientMessage(Component.translatable("message.jadetransmutavel.upgraded",next+1),true);}
        }
    }

    public record ToggleWingsPayload() implements CustomPacketPayload {
        public static final Type<ToggleWingsPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(MODID,"toggle_wings"));
        public static final StreamCodec<RegistryFriendlyByteBuf,ToggleWingsPayload> STREAM_CODEC=StreamCodec.unit(new ToggleWingsPayload());
        @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
        public static void handle(ToggleWingsPayload payload,IPayloadContext ctx){ctx.enqueueWork(()->{
            if(!(ctx.player() instanceof ServerPlayer p))return;ItemStack s=p.getMainHandItem();
            if(s.getItem() instanceof TransmutableItem&&TransmutableItem.form(s).equals("wings")&&!p.onGround()&&p.getDeltaMovement().y<0D)p.startFallFlying();
        });}
    }
    public static void registerPayloads(RegisterPayloadHandlersEvent e){e.registrar("1").playToServer(ToggleWingsPayload.TYPE,ToggleWingsPayload.STREAM_CODEC,ToggleWingsPayload::handle);}
    @SubscribeEvent public static void registerPayloadsEvent(RegisterPayloadHandlersEvent e){registerPayloads(e);}

    @EventBusSubscriber(modid=MODID,value=Dist.CLIENT)
    public static final class ClientEvents {
        private static long lastSpace=0;
        @SubscribeEvent public static void key(InputEvent.Key e){
            if(e.getKey()!=GLFW.GLFW_KEY_SPACE||e.getAction()!=GLFW.GLFW_PRESS)return;
            net.minecraft.client.player.LocalPlayer p=net.minecraft.client.Minecraft.getInstance().player;
            if(p==null||p.onGround()||p.getDeltaMovement().y>=0D)return;
            ItemStack s=p.getMainHandItem();if(!(s.getItem() instanceof TransmutableItem)||!TransmutableItem.form(s).equals("wings"))return;
            long now=System.currentTimeMillis();if(now-lastSpace<=330L){PacketDistributor.sendToServer(new ToggleWingsPayload());lastSpace=0;}else lastSpace=now;
        }
    }
}
