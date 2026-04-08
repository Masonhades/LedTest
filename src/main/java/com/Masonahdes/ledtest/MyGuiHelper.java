package com.Masonahdes.ledtest;

import com.lowdragmc.lowdraglib2.LDLib2;
import com.lowdragmc.lowdraglib2.gui.ColorPattern;
import com.lowdragmc.lowdraglib2.gui.slot.ItemHandlerSlot;
import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.SupplierDataSource;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.elements.*;
import com.lowdragmc.lowdraglib2.gui.ui.elements.inventory.InventorySlots;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEventListener;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.gui.ui.style.StylesheetManager;
import com.lowdragmc.lowdraglib2.gui.ui.styletemplate.Sprites;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.appliedenergistics.yoga.YogaAlign;
import org.appliedenergistics.yoga.YogaFlexDirection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicInteger;

public class MyGuiHelper {

    private static final Logger log = LoggerFactory.getLogger(MyGuiHelper.class);

    public static class UIData {

        public final ItemStackHandler itemHandler = new ItemStackHandler(2);
        public final FluidTank fluidTank = new FluidTank(2000);
        public boolean bool = true;
        public String string = "hello";
        public float number = 0.5f;

        public boolean isRunning = false;
        public int serverTicks = 0;
        public static final int DURATION = 100;
        public float progress = 0.0f;
    }

    public static ModularUI createModularUI(Player player) {
        UIData data = new UIData();
        var valueHolder = new AtomicInteger(0);
        var button = new UIElement().setId("button");
        //вкладка 1: текущий UI
        UIElement mainTab = new UIElement()
                .addChildren(
                        new UIElement().addChildren(
                                new ItemSlot().bind(data.itemHandler, 0),
                                new ItemSlot().bind(new ItemHandlerSlot(data.itemHandler, 1).setCanTake(p -> false)),
                                new FluidSlot().bind(data.fluidTank, 0)
                        ).layout(l -> l.gapAll(2).flexDirection(YogaFlexDirection.ROW)),

                        new UIElement().addChildren(
                                new Switch().bind(DataBindingBuilder.bool(
                                        () -> data.bool,
                                        value -> data.bool = value
                                ).build()),
                                new TextField().bind(DataBindingBuilder.string(
                                        () -> data.string,
                                        value -> data.string = value
                                ).build()),
                                new Scroller.Horizontal().bind(DataBindingBuilder.floatVal(
                                        () -> data.number,
                                        value -> data.number = value
                                ).build()),
                                new Label().bind(DataBindingBuilder.componentS2C(() ->
                                        Component.literal("s->c only: ")
                                                .append(Component.literal(String.valueOf(data.bool)).withStyle(ChatFormatting.AQUA)).append(" ")
                                                .append(Component.literal(data.string).withStyle(ChatFormatting.RED)).append(" ")
                                                .append(Component.literal("%.2f".formatted(data.number)).withStyle(ChatFormatting.YELLOW))
                                ).build())
                        ).layout(l -> l.gapAll(2)),

                        new Button().setText("Swap Fluid")
                                .addServerEventListener(UIEvents.MOUSE_DOWN, e -> {
                                    if (data.fluidTank.getFluid().getFluid() == Fluids.WATER) {
                                        data.fluidTank.setFluid(new FluidStack(Fluids.LAVA, 1000));
                                    } else {
                                        data.fluidTank.setFluid(new FluidStack(Fluids.WATER, 1000));
                                    }
                                }),

                        new InventorySlots()
                )
                .layout(l -> l.gapAll(5));

        //вкладка 2
        UIElement secondTab = new UIElement()

                .addChildren(

                        new Label().setText("Data Bindings")
                                .textStyle(textStyle -> textStyle.textAlignHorizontal(Horizontal.CENTER)),
                        new UIElement().layout(layout -> layout.flexDirection(YogaFlexDirection.ROW)).addChildren(
                                new Button().setText("-")
                                        .setOnClick(e -> {
                                            if (valueHolder.get() > 0) {
                                                valueHolder.decrementAndGet();
                                            }
                                        }),
                                new TextField()
                                        .setNumbersOnlyInt(0, 100)
                                        .setValue(String.valueOf(valueHolder.get()))
                                        .bindObserver(value -> valueHolder.set(Integer.parseInt(value)))
                                        .bindDataSource(SupplierDataSource.of(() -> String.valueOf(valueHolder.get())))
                                        .layout(layout -> layout.flex(1)),
                                new Button().setText("+")
                                        .setOnClick(e -> {
                                            if (valueHolder.get() < 100) {
                                                valueHolder.incrementAndGet();
                                            }
                                        })
                        ),
                        new Label().bindDataSource(SupplierDataSource.of(() -> Component.literal("Binding: ").append(String.valueOf(valueHolder.get())))),
                        new ProgressBar()
                                .setProgress(valueHolder.get() / 100f)
                                .bindDataSource(SupplierDataSource.of(() -> valueHolder.get() / 100f))
                                .label(label -> label.bindDataSource(SupplierDataSource.of(() -> Component.literal("Progress: ").append(String.valueOf(valueHolder.get()))))),
                        new InventorySlots()
                ).style(style -> style.background(Sprites.BORDER));

        //вкладка 3
        Button startButton = (Button) new Button()
                .setText("▶ Start")

                // ✅ Клиент: анимация нажатия
                .addEventListener(UIEvents.MOUSE_DOWN, e -> {
                    e.currentElement.style(s -> s.opacity(0.95f));
                })
                .addEventListener(UIEvents.MOUSE_UP, e -> {
                    e.currentElement.style(s -> s.opacity(1.0f));
                })

                // ✅ Сервер: логика запуска
                .addServerEventListener(UIEvents.MOUSE_DOWN, e -> {
                    LDLib2.LOGGER.info("Start button pressed by {}");
                    if (!data.isRunning) {
                        data.isRunning = true;
                        data.serverTicks = 0;
                    }
                });
        Label progressLabel = (Label) new Label()
                .bind(DataBindingBuilder.componentS2C(() ->
                        Component.literal((int) (data.progress * 100) + "%")
                                .withStyle(ChatFormatting.YELLOW)
                ).build())
                .layout(l -> l.alignSelf(YogaAlign.CENTER));
        ProgressBar progressBar = (ProgressBar) new ProgressBar()
                .progressBarStyle(s -> s.interpolate(true).interpolateStep(0.02f))
                .bind(DataBindingBuilder.floatVal(
                        () -> data.progress,
                        v -> {}
                ).build());

        UIElement thirdTab = new UIElement()
                .layout(l -> l
                        .flexDirection(YogaFlexDirection.COLUMN)
                        .gapAll(8)
                        .paddingAll(12)
                )
                .addChildren(
                        new Label()
                                .setText(Component.literal("Progress"))
                                .layout(l -> l.alignSelf(YogaAlign.CENTER)),

                        progressBar,
                        progressLabel,
                        startButton,

                        new InventorySlots().layout(l -> l.marginTop(8))
                );

        // TabView
        TabView tabView = new TabView()
                .addTab(new Tab().setText("Main"), mainTab)
                .addTab(new Tab().setText("Second"), secondTab)
                .addTab(new Tab().setText("Third"), thirdTab);

        //root
        var root = new UIElement();
        root.addChildren(
                new Label().setText("Data Between Screen and Menu"),
                tabView
        ).addClass("panel_bg");

        thirdTab.addEventListener(UIEvents.TICK, event -> {
            if (!data.isRunning ) return;
            LDLib2.LOGGER.info("Progress tick: {}/{}", data.serverTicks, UIData.DURATION);
            data.serverTicks++;
            data.progress = Math.min(1.0f, (float) data.serverTicks / UIData.DURATION);

            if (data.serverTicks >= UIData.DURATION) {
                data.isRunning = false;
                data.serverTicks = 0;
            }
        });

        ModularUI modularUI = ModularUI.of(
                UI.of(root, StylesheetManager.INSTANCE.getStylesheetSafe(StylesheetManager.GDP)),
                player
        );


        return modularUI;
    }

}