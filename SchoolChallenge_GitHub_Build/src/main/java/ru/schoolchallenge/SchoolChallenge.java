package ru.schoolchallenge;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(SchoolChallenge.MOD_ID)
public class SchoolChallenge {
    public static final String MOD_ID = "schoolchallenge";

    public SchoolChallenge() {
        ModNetwork.register();
        QuizEvents.register();
    }
}
