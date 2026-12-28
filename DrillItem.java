package ru.drillmod;

import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.UnbreakableComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.ToolMaterials;

public class DrillItem extends PickaxeItem {
    public final int size;          // сторона квадрата копания
    private final float speed;
    private final boolean breaksAll; // копает любые ломаемые блоки

    public DrillItem(ToolMaterial material, int size, float speed, boolean breaksAll) {
        super(material, new Settings()
                .attributeModifiers(PickaxeItem.createAttributeModifiers(ToolMaterials.DIAMOND, 1.0f, -2.8f))
                .component(DataComponentTypes.UNBREAKABLE, new UnbreakableComponent(true)));
        this.size = size;
        this.speed = speed;
        this.breaksAll = breaksAll;
    }

    @Override
    public float getMiningSpeed(ItemStack stack, BlockState state) {
        if (breaksAll) return speed;
        return super.getMiningSpeed(stack, state) > 1.0f ? speed : 1.0f;
    }

    @Override
    public boolean isCorrectForDrops(ItemStack stack, BlockState state) {
        return breaksAll || super.isCorrectForDrops(stack, state);
    }
}
