package dev.visfox.forbiddenreforged;

import java.util.Random;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;

public final class TaintLogTextureVariant {
   public static final int STANDARD = 0;
   public static final int GROSS = 1;
   public static final int GROSS_2 = 2;

   private TaintLogTextureVariant() {
   }

   public static int select(int side, int x, int y, int z) {
      Random random = new Random((long)(side + y + x * z));
      if (random.nextInt(100) < 75) {
         return 0;
      } else {
         return random.nextBoolean() ? 1 : 2;
      }
   }

   public static int variantForDirection(Axis axis, Direction direction, int x, int y, int z) {
      return direction.getAxis() == axis ? 0 : select(direction.get3DDataValue(), x, y, z);
   }

   public static int selectSeeded(long seed, int side) {
      Random random = new Random(seed ^ (long)side + 1L);
      if (random.nextInt(100) < 75) {
         return 0;
      } else {
         return random.nextBoolean() ? 1 : 2;
      }
   }
}
