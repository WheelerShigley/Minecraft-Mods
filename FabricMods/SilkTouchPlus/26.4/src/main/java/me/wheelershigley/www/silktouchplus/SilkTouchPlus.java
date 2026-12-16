package me.wheelershigley.www.silktouchplus;

import net.fabricmc.api.ModInitializer;

import static me.wheelershigley.www.silktouchplus.registrations.GameRuleRegistrator.registerGameRules;
import static me.wheelershigley.www.silktouchplus.registrations.itemDropRegistrations.registerCakeDrop;
import static me.wheelershigley.www.silktouchplus.registrations.itemDropRegistrations.registerDirtDropChanges;

//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;

public class SilkTouchPlus implements ModInitializer {
    public static final String MOD_ID = "silk_touch_plus";
    //public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        registerGameRules();

        registerCakeDrop();
        registerDirtDropChanges();
    }
}