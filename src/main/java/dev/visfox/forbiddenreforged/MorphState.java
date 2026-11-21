package dev.visfox.forbiddenreforged;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public record MorphState(int phase, List<ItemEnchantments> sets, List<String> names) {
   public static final int PHASES = 3;
   public static final MorphState EMPTY = new MorphState(
      0, List.of(ItemEnchantments.EMPTY, ItemEnchantments.EMPTY, ItemEnchantments.EMPTY), List.of("", "", "")
   );
   public static final Codec<MorphState> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
               Codec.intRange(0, 2).fieldOf("phase").forGetter(MorphState::phase),
               ItemEnchantments.CODEC.listOf(3, 3).fieldOf("sets").forGetter(MorphState::sets),
               Codec.STRING.listOf(3, 3).fieldOf("names").forGetter(MorphState::names)
            )
            .apply(instance, MorphState::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, MorphState> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      MorphState::phase,
      ItemEnchantments.STREAM_CODEC.apply(ByteBufCodecs.list(3)),
      MorphState::sets,
      ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(3)),
      MorphState::names,
      MorphState::new
   );

   public MorphState(int phase, List<ItemEnchantments> sets, List<String> names) {
      sets = List.copyOf(sets);
      names = List.copyOf(names);
      if (sets.size() == 3 && names.size() == 3 && phase >= 0 && phase < 3) {
         this.phase = phase;
         this.sets = sets;
         this.names = names;
      } else {
         throw new IllegalArgumentException("morph state needs three slots and a phase in range");
      }
   }

   public MorphState store(ItemEnchantments set, String name) {
      ItemEnchantments[] nextSets = this.sets.toArray(ItemEnchantments[]::new);
      String[] nextNames = this.names.toArray(String[]::new);
      nextSets[this.phase] = set;
      nextNames[this.phase] = name;
      return new MorphState(this.phase, List.of(nextSets), List.of(nextNames));
   }

   public MorphState advance() {
      return new MorphState((this.phase + 1) % 3, this.sets, this.names);
   }

   public int tintColor() {
      return switch (this.phase) {
         case 1 -> -16772916;
         case 2 -> -1713664;
         default -> -6815744;
      };
   }

   public ItemEnchantments currentSet() {
      return this.sets.get(this.phase);
   }

   public String currentName() {
      return this.names.get(this.phase);
   }
}
