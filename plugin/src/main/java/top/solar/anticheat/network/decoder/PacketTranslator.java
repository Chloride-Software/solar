package top.solar.anticheat.network.decoder;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.protocol.player.InteractionHand;
import com.github.retrooper.packetevents.protocol.potion.PotionType;
import com.github.retrooper.packetevents.protocol.world.BlockFace;
import com.github.retrooper.packetevents.protocol.world.Location;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.util.Vector3f;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientAnimation;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientEntityAction;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientHeldItemChange;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientKeepAlive;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPong;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientTeleportConfirm;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientUseItem;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientWindowConfirmation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerBlockChange;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDestroyEntities;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEffect;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityPositionSync;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityRelativeMove;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityRelativeMoveAndRotation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityRotation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityTeleport;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityVelocity;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerBlockAction;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerExplosion;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerAbilities;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerKeepAlive;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerMultiBlockChange;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPing;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerPositionAndLook;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerRemoveEntityEffect;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnEntity;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnPlayer;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerUpdateAttributes;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerWindowConfirmation;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.BlockDigEvent;
import top.solar.anticheat.network.packet.client.BlockPlaceEvent;
import top.solar.anticheat.network.packet.client.ClientKeepAliveEvent;
import top.solar.anticheat.network.packet.client.ClientTransactionEvent;
import top.solar.anticheat.network.packet.client.EntityActionEvent;
import top.solar.anticheat.network.packet.client.FlyingEvent;
import top.solar.anticheat.network.packet.client.HeldItemEvent;
import top.solar.anticheat.network.packet.client.SwingEvent;
import top.solar.anticheat.network.packet.client.TeleportConfirmEvent;
import top.solar.anticheat.network.packet.client.UseEntityEvent;
import top.solar.anticheat.network.packet.client.UseItemEvent;
import top.solar.anticheat.network.packet.server.AttributeSnapshot;
import top.solar.anticheat.network.packet.server.BlockChangeEvent;
import top.solar.anticheat.network.packet.server.BlockSnapshot;
import top.solar.anticheat.network.packet.server.DestroyEntitiesEvent;
import top.solar.anticheat.network.packet.server.EntityEffectEvent;
import top.solar.anticheat.network.packet.server.EntityRelativeMoveEvent;
import top.solar.anticheat.network.packet.server.EntityTeleportEvent;
import top.solar.anticheat.network.packet.server.EntityVelocityEvent;
import top.solar.anticheat.network.packet.server.AbilitiesEvent;
import top.solar.anticheat.network.packet.server.BlockActionEvent;
import top.solar.anticheat.network.packet.server.ExplosionEvent;
import top.solar.anticheat.network.packet.server.ModifierSnapshot;
import top.solar.anticheat.network.packet.server.MultiBlockChangeEvent;
import top.solar.anticheat.network.packet.server.PlayerTeleportEvent;
import top.solar.anticheat.network.packet.server.RemoveEntityEffectEvent;
import top.solar.anticheat.network.packet.server.ServerKeepAliveEvent;
import top.solar.anticheat.network.packet.server.ServerTransactionEvent;
import top.solar.anticheat.network.packet.server.SpawnPlayerEvent;
import top.solar.anticheat.network.packet.server.UpdateAttributesEvent;
import top.solar.anticheat.network.packet.type.DigAction;
import top.solar.anticheat.network.packet.type.Face;
import top.solar.anticheat.network.packet.type.Hand;
import top.solar.anticheat.network.packet.type.ModifierOperation;
import top.solar.anticheat.network.packet.type.PlayerAction;
import top.solar.anticheat.network.packet.type.UseAction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class PacketTranslator {
    private final Map<PacketTypeCommon, PacketDecoder<PacketReceiveEvent>> clientDecoders = new HashMap<>();
    private final Map<PacketTypeCommon, PacketDecoder<PacketSendEvent>> serverDecoders = new HashMap<>();

    public PacketTranslator() {
        this.client(PacketType.Play.Client.PLAYER_FLYING, PacketTranslator::flying);
        this.client(PacketType.Play.Client.PLAYER_POSITION, PacketTranslator::flying);
        this.client(PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION, PacketTranslator::flying);
        this.client(PacketType.Play.Client.PLAYER_ROTATION, PacketTranslator::flying);
        this.client(PacketType.Play.Client.INTERACT_ENTITY, PacketTranslator::useEntity);
        this.client(PacketType.Play.Client.ANIMATION, PacketTranslator::swing);
        this.client(PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT, PacketTranslator::blockPlace);
        this.client(PacketType.Play.Client.PLAYER_DIGGING, PacketTranslator::blockDig);
        this.client(PacketType.Play.Client.ENTITY_ACTION, PacketTranslator::entityAction);
        this.client(PacketType.Play.Client.HELD_ITEM_CHANGE, PacketTranslator::heldItem);
        this.client(PacketType.Play.Client.KEEP_ALIVE, PacketTranslator::clientKeepAlive);
        this.client(PacketType.Play.Client.WINDOW_CONFIRMATION, PacketTranslator::clientTransaction);
        this.client(PacketType.Play.Client.PONG, PacketTranslator::clientPong);
        this.client(PacketType.Play.Client.USE_ITEM, PacketTranslator::useItem);
        this.client(PacketType.Play.Client.TELEPORT_CONFIRM, PacketTranslator::teleportConfirm);

        this.server(PacketType.Play.Server.KEEP_ALIVE, PacketTranslator::serverKeepAlive);
        this.server(PacketType.Play.Server.WINDOW_CONFIRMATION, PacketTranslator::serverTransaction);
        this.server(PacketType.Play.Server.PING, PacketTranslator::serverPing);
        this.server(PacketType.Play.Server.ENTITY_RELATIVE_MOVE, PacketTranslator::entityRelativeMove);
        this.server(PacketType.Play.Server.ENTITY_RELATIVE_MOVE_AND_ROTATION, PacketTranslator::entityRelativeMoveAndRotation);
        this.server(PacketType.Play.Server.ENTITY_ROTATION, PacketTranslator::entityRotation);
        this.server(PacketType.Play.Server.ENTITY_TELEPORT, PacketTranslator::entityTeleport);
        this.server(PacketType.Play.Server.ENTITY_POSITION_SYNC, PacketTranslator::entityPositionSync);
        this.server(PacketType.Play.Server.SPAWN_PLAYER, PacketTranslator::spawnPlayer);
        this.server(PacketType.Play.Server.SPAWN_ENTITY, PacketTranslator::spawnEntity);
        this.server(PacketType.Play.Server.DESTROY_ENTITIES, PacketTranslator::destroyEntities);
        this.server(PacketType.Play.Server.PLAYER_POSITION_AND_LOOK, PacketTranslator::playerTeleport);
        this.server(PacketType.Play.Server.BLOCK_CHANGE, PacketTranslator::blockChange);
        this.server(PacketType.Play.Server.MULTI_BLOCK_CHANGE, PacketTranslator::multiBlockChange);
        this.server(PacketType.Play.Server.ENTITY_EFFECT, PacketTranslator::entityEffect);
        this.server(PacketType.Play.Server.REMOVE_ENTITY_EFFECT, PacketTranslator::removeEntityEffect);
        this.server(PacketType.Play.Server.UPDATE_ATTRIBUTES, PacketTranslator::updateAttributes);
        this.server(PacketType.Play.Server.ENTITY_VELOCITY, PacketTranslator::entityVelocity);
        this.server(PacketType.Play.Server.EXPLOSION, PacketTranslator::explosion);
        this.server(PacketType.Play.Server.PLAYER_ABILITIES, PacketTranslator::abilities);
        this.server(PacketType.Play.Server.BLOCK_ACTION, PacketTranslator::blockAction);
    }

    private static AcPacketEvent flying(final PacketReceiveEvent event) {
        final WrapperPlayClientPlayerFlying wrapper = new WrapperPlayClientPlayerFlying(event);
        final Location location = wrapper.getLocation();
        return new FlyingEvent(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch(), wrapper.isOnGround(), wrapper.hasPositionChanged(), wrapper.hasRotationChanged());
    }

    private static AcPacketEvent useEntity(final PacketReceiveEvent event) {
        final WrapperPlayClientInteractEntity wrapper = new WrapperPlayClientInteractEntity(event);
        final UseAction action;
        switch (wrapper.getAction()) {
            case ATTACK:
                action = UseAction.ATTACK;
                break;
            case INTERACT_AT:
                action = UseAction.INTERACT_AT;
                break;
            default:
                action = UseAction.INTERACT;
                break;
        }
        return new UseEntityEvent(wrapper.getEntityId(), action, hand(wrapper.getHand()));
    }

    private static AcPacketEvent swing(final PacketReceiveEvent event) {
        return new SwingEvent(hand(new WrapperPlayClientAnimation(event).getHand()));
    }

    private static AcPacketEvent blockPlace(final PacketReceiveEvent event) {
        final WrapperPlayClientPlayerBlockPlacement wrapper = new WrapperPlayClientPlayerBlockPlacement(event);
        final Vector3i position = wrapper.getBlockPosition();
        final Vector3f cursor = wrapper.getCursorPosition();
        return new BlockPlaceEvent(position.getX(), position.getY(), position.getZ(), face(wrapper.getFace()), cursor == null ? 0.0F : cursor.getX(), cursor == null ? 0.0F : cursor.getY(), cursor == null ? 0.0F : cursor.getZ(), wrapper.getItemStack().isPresent(), hand(wrapper.getHand()));
    }

    private static AcPacketEvent blockDig(final PacketReceiveEvent event) {
        final WrapperPlayClientPlayerDigging wrapper = new WrapperPlayClientPlayerDigging(event);
        final Vector3i position = wrapper.getBlockPosition();
        final DigAction action;
        switch (wrapper.getAction()) {
            case START_DIGGING:
                action = DigAction.START;
                break;
            case CANCELLED_DIGGING:
                action = DigAction.CANCEL;
                break;
            case FINISHED_DIGGING:
                action = DigAction.FINISH;
                break;
            case DROP_ITEM_STACK:
                action = DigAction.DROP_STACK;
                break;
            case DROP_ITEM:
                action = DigAction.DROP_ITEM;
                break;
            case RELEASE_USE_ITEM:
                action = DigAction.RELEASE_USE_ITEM;
                break;
            default:
                action = DigAction.OTHER;
                break;
        }
        return new BlockDigEvent(action, position.getX(), position.getY(), position.getZ(), face(wrapper.getBlockFace()));
    }

    private static AcPacketEvent entityAction(final PacketReceiveEvent event) {
        final WrapperPlayClientEntityAction wrapper = new WrapperPlayClientEntityAction(event);
        final PlayerAction action;
        switch (wrapper.getAction()) {
            case START_SNEAKING:
                action = PlayerAction.START_SNEAKING;
                break;
            case STOP_SNEAKING:
                action = PlayerAction.STOP_SNEAKING;
                break;
            case LEAVE_BED:
                action = PlayerAction.LEAVE_BED;
                break;
            case START_SPRINTING:
                action = PlayerAction.START_SPRINTING;
                break;
            case STOP_SPRINTING:
                action = PlayerAction.STOP_SPRINTING;
                break;
            case START_JUMPING_WITH_HORSE:
                action = PlayerAction.START_JUMPING_WITH_HORSE;
                break;
            case STOP_JUMPING_WITH_HORSE:
                action = PlayerAction.STOP_JUMPING_WITH_HORSE;
                break;
            case OPEN_HORSE_INVENTORY:
                action = PlayerAction.OPEN_HORSE_INVENTORY;
                break;
            default:
                action = PlayerAction.OTHER;
                break;
        }
        return new EntityActionEvent(wrapper.getEntityId(), action, wrapper.getJumpBoost());
    }

    private static AcPacketEvent heldItem(final PacketReceiveEvent event) {
        return new HeldItemEvent(new WrapperPlayClientHeldItemChange(event).getSlot());
    }

    private static AcPacketEvent clientKeepAlive(final PacketReceiveEvent event) {
        return new ClientKeepAliveEvent(new WrapperPlayClientKeepAlive(event).getId());
    }

    private static AcPacketEvent clientTransaction(final PacketReceiveEvent event) {
        return new ClientTransactionEvent(new WrapperPlayClientWindowConfirmation(event).getActionId());
    }

    private static AcPacketEvent clientPong(final PacketReceiveEvent event) {
        return new ClientTransactionEvent(new WrapperPlayClientPong(event).getId());
    }

    private static AcPacketEvent useItem(final PacketReceiveEvent event) {
        return new UseItemEvent(hand(new WrapperPlayClientUseItem(event).getHand()));
    }

    private static AcPacketEvent teleportConfirm(final PacketReceiveEvent event) {
        return new TeleportConfirmEvent(new WrapperPlayClientTeleportConfirm(event).getTeleportId());
    }

    private static AcPacketEvent serverKeepAlive(final PacketSendEvent event) {
        return new ServerKeepAliveEvent(new WrapperPlayServerKeepAlive(event).getId());
    }

    private static AcPacketEvent serverTransaction(final PacketSendEvent event) {
        return new ServerTransactionEvent(new WrapperPlayServerWindowConfirmation(event).getActionId());
    }

    private static AcPacketEvent serverPing(final PacketSendEvent event) {
        return new ServerTransactionEvent(new WrapperPlayServerPing(event).getId());
    }

    private static AcPacketEvent entityRelativeMove(final PacketSendEvent event) {
        final WrapperPlayServerEntityRelativeMove wrapper = new WrapperPlayServerEntityRelativeMove(event);
        return new EntityRelativeMoveEvent(wrapper.getEntityId(), wrapper.getDeltaX(), wrapper.getDeltaY(), wrapper.getDeltaZ(), 0.0F, 0.0F, true, false, wrapper.isOnGround());
    }

    private static AcPacketEvent entityRelativeMoveAndRotation(final PacketSendEvent event) {
        final WrapperPlayServerEntityRelativeMoveAndRotation wrapper = new WrapperPlayServerEntityRelativeMoveAndRotation(event);
        return new EntityRelativeMoveEvent(wrapper.getEntityId(), wrapper.getDeltaX(), wrapper.getDeltaY(), wrapper.getDeltaZ(), wrapper.getYaw(), wrapper.getPitch(), true, true, wrapper.isOnGround());
    }

    private static AcPacketEvent entityRotation(final PacketSendEvent event) {
        final WrapperPlayServerEntityRotation wrapper = new WrapperPlayServerEntityRotation(event);
        return new EntityRelativeMoveEvent(wrapper.getEntityId(), 0.0D, 0.0D, 0.0D, wrapper.getYaw(), wrapper.getPitch(), false, true, wrapper.isOnGround());
    }

    private static AcPacketEvent entityTeleport(final PacketSendEvent event) {
        final WrapperPlayServerEntityTeleport wrapper = new WrapperPlayServerEntityTeleport(event);
        final Vector3d position = wrapper.getPosition();
        return new EntityTeleportEvent(wrapper.getEntityId(), position.getX(), position.getY(), position.getZ(), wrapper.getYaw(), wrapper.getPitch(), wrapper.isOnGround());
    }

    private static AcPacketEvent spawnPlayer(final PacketSendEvent event) {
        final WrapperPlayServerSpawnPlayer wrapper = new WrapperPlayServerSpawnPlayer(event);
        final Vector3d position = wrapper.getPosition();
        return new SpawnPlayerEvent(wrapper.getEntityId(), wrapper.getUUID(), position.getX(), position.getY(), position.getZ(), wrapper.getYaw(), wrapper.getPitch());
    }

    private static AcPacketEvent spawnEntity(final PacketSendEvent event) {
        final WrapperPlayServerSpawnEntity wrapper = new WrapperPlayServerSpawnEntity(event);
        if (wrapper.getEntityType() != EntityTypes.PLAYER) {
            return null;
        }
        final Vector3d position = wrapper.getPosition();
        final UUID uuid = wrapper.getUUID().orElse(null);
        return new SpawnPlayerEvent(wrapper.getEntityId(), uuid, position.getX(), position.getY(), position.getZ(), wrapper.getYaw(), wrapper.getPitch());
    }

    private static AcPacketEvent entityPositionSync(final PacketSendEvent event) {
        final WrapperPlayServerEntityPositionSync wrapper = new WrapperPlayServerEntityPositionSync(event);
        final Vector3d position = wrapper.getValues().getPosition();
        return new EntityTeleportEvent(wrapper.getId(), position.getX(), position.getY(), position.getZ(), wrapper.getYRot(), wrapper.getXRot(), wrapper.isOnGround());
    }

    @SuppressWarnings("deprecation")
    private static AcPacketEvent abilities(final PacketSendEvent event) {
        return new AbilitiesEvent(new WrapperPlayServerPlayerAbilities(event).isFlightAllowed());
    }

    private static AcPacketEvent blockAction(final PacketSendEvent event) {
        final Vector3i position = new WrapperPlayServerBlockAction(event).getBlockPosition();
        return new BlockActionEvent(position.getX(), position.getY(), position.getZ());
    }

    private static AcPacketEvent explosion(final PacketSendEvent event) {
        final WrapperPlayServerExplosion wrapper = new WrapperPlayServerExplosion(event);
        final Vector3d knockback = wrapper.getKnockback();
        if (knockback != null) {
            return new ExplosionEvent(knockback.getX(), knockback.getY(), knockback.getZ());
        }
        final Vector3f motion = wrapper.getPlayerMotion();
        if (motion != null) {
            return new ExplosionEvent(motion.getX(), motion.getY(), motion.getZ());
        }
        return new ExplosionEvent(0.0D, 0.0D, 0.0D);
    }

    private static AcPacketEvent destroyEntities(final PacketSendEvent event) {
        return new DestroyEntitiesEvent(new WrapperPlayServerDestroyEntities(event).getEntityIds().clone());
    }

    private static AcPacketEvent playerTeleport(final PacketSendEvent event) {
        final WrapperPlayServerPlayerPositionAndLook wrapper = new WrapperPlayServerPlayerPositionAndLook(event);
        return new PlayerTeleportEvent(wrapper.getX(), wrapper.getY(), wrapper.getZ(), wrapper.getYaw(), wrapper.getPitch(), wrapper.getRelativeFlags().getMask(), wrapper.getTeleportId());
    }

    private static AcPacketEvent blockChange(final PacketSendEvent event) {
        final WrapperPlayServerBlockChange wrapper = new WrapperPlayServerBlockChange(event);
        final Vector3i position = wrapper.getBlockPosition();
        return new BlockChangeEvent(position.getX(), position.getY(), position.getZ(), wrapper.getBlockId());
    }

    private static AcPacketEvent multiBlockChange(final PacketSendEvent event) {
        final WrapperPlayServerMultiBlockChange wrapper = new WrapperPlayServerMultiBlockChange(event);
        final WrapperPlayServerMultiBlockChange.EncodedBlock[] encoded = wrapper.getBlocks();
        final BlockSnapshot[] blocks = new BlockSnapshot[encoded.length];
        for (int i = 0; i < encoded.length; i++) {
            blocks[i] = new BlockSnapshot(encoded[i].getX(), encoded[i].getY(), encoded[i].getZ(), encoded[i].getBlockId());
        }
        return new MultiBlockChangeEvent(wrapper.getChunkPosition().getX(), wrapper.getChunkPosition().getZ(), blocks);
    }

    private static AcPacketEvent entityEffect(final PacketSendEvent event) {
        final WrapperPlayServerEntityEffect wrapper = new WrapperPlayServerEntityEffect(event);
        return new EntityEffectEvent(wrapper.getEntityId(), effectKey(wrapper.getPotionType()), wrapper.getEffectAmplifier(), wrapper.getEffectDurationTicks());
    }

    private static AcPacketEvent removeEntityEffect(final PacketSendEvent event) {
        final WrapperPlayServerRemoveEntityEffect wrapper = new WrapperPlayServerRemoveEntityEffect(event);
        return new RemoveEntityEffectEvent(wrapper.getEntityId(), effectKey(wrapper.getPotionType()));
    }

    @SuppressWarnings("deprecation")
    private static AcPacketEvent updateAttributes(final PacketSendEvent event) {
        final WrapperPlayServerUpdateAttributes wrapper = new WrapperPlayServerUpdateAttributes(event);
        final List<AttributeSnapshot> attributes = new ArrayList<>();
        for (final WrapperPlayServerUpdateAttributes.Property property : wrapper.getProperties()) {
            final List<ModifierSnapshot> modifiers = new ArrayList<>();
            for (final WrapperPlayServerUpdateAttributes.PropertyModifier modifier : property.getModifiers()) {
                modifiers.add(new ModifierSnapshot(modifier.getUUID(), modifier.getAmount(), operation(modifier.getOperation())));
            }
            attributes.add(new AttributeSnapshot(attributeKey(property.getKey()), property.getValue(), modifiers));
        }
        return new UpdateAttributesEvent(wrapper.getEntityId(), attributes);
    }

    private static AcPacketEvent entityVelocity(final PacketSendEvent event) {
        final WrapperPlayServerEntityVelocity wrapper = new WrapperPlayServerEntityVelocity(event);
        final Vector3d velocity = wrapper.getVelocity();
        return new EntityVelocityEvent(wrapper.getEntityId(), velocity.getX(), velocity.getY(), velocity.getZ());
    }

    private static String effectKey(final PotionType type) {
        return type.getName().getKey().toLowerCase(Locale.ROOT);
    }

    private static String attributeKey(final String raw) {
        String key = raw.toLowerCase(Locale.ROOT);
        final int colon = key.indexOf(':');
        if (colon >= 0) {
            key = key.substring(colon + 1);
        }
        final int dot = key.indexOf('.');
        if (dot >= 0) {
            key = key.substring(dot + 1);
        }
        return key.replace("_", "");
    }

    private static Hand hand(final InteractionHand hand) {
        return hand == InteractionHand.OFF_HAND ? Hand.OFF : Hand.MAIN;
    }

    private static ModifierOperation operation(final WrapperPlayServerUpdateAttributes.PropertyModifier.Operation operation) {
        switch (operation) {
            case MULTIPLY_BASE:
                return ModifierOperation.MULTIPLY_BASE;
            case MULTIPLY_TOTAL:
                return ModifierOperation.MULTIPLY_TOTAL;
            default:
                return ModifierOperation.ADDITION;
        }
    }

    private static Face face(final BlockFace face) {
        if (face == null) {
            return Face.OTHER;
        }
        switch (face) {
            case DOWN:
                return Face.DOWN;
            case UP:
                return Face.UP;
            case NORTH:
                return Face.NORTH;
            case SOUTH:
                return Face.SOUTH;
            case WEST:
                return Face.WEST;
            case EAST:
                return Face.EAST;
            default:
                return Face.OTHER;
        }
    }

    public PacketDecoder<PacketReceiveEvent> clientDecoder(final PacketTypeCommon type) {
        return this.clientDecoders.get(type);
    }

    public PacketDecoder<PacketSendEvent> serverDecoder(final PacketTypeCommon type) {
        return this.serverDecoders.get(type);
    }

    private void client(final PacketTypeCommon type, final PacketDecoder<PacketReceiveEvent> decoder) {
        this.clientDecoders.put(type, decoder);
    }

    private void server(final PacketTypeCommon type, final PacketDecoder<PacketSendEvent> decoder) {
        this.serverDecoders.put(type, decoder);
    }
}
