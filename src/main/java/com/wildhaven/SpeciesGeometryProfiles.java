package com.wildhaven;

import java.util.Map;
import net.minecraft.client.model.geom.builders.LayerDefinition;

/** Generated geometry family and silhouette variation for every registered animal. */
final class SpeciesGeometryProfiles {
    enum Family {
        ELEPHANT, FELINE, LONG_NECK, HORNED, HEAVY, BEAR, BIRD, AQUATIC,
        REPTILE, SNAKE, MARSUPIAL, PRIMATE, XENARTHRAN, CANID, RODENT,
        ARTHROPOD, QUADRUPED
    }

    record Profile(Family family, float width, float height, float length, float tail) {}

    private static final Map<String, Profile> PROFILES = Map.ofEntries(
            Map.entry("giraffe", new Profile(Family.LONG_NECK, 1.059F, 1.080F, 1.084F, 0.981F)),
            Map.entry("zebra", new Profile(Family.QUADRUPED, 1.026F, 1.014F, 1.041F, 0.963F)),
            Map.entry("african_elephant", new Profile(Family.ELEPHANT, 1.074F, 1.109F, 1.018F, 1.022F)),
            Map.entry("white_rhino", new Profile(Family.HEAVY, 1.079F, 1.084F, 1.062F, 1.036F)),
            Map.entry("hippo", new Profile(Family.HEAVY, 1.056F, 1.041F, 1.063F, 0.993F)),
            Map.entry("wildebeest", new Profile(Family.HORNED, 1.039F, 0.983F, 0.976F, 1.057F)),
            Map.entry("impala", new Profile(Family.HORNED, 1.048F, 0.988F, 1.037F, 0.964F)),
            Map.entry("thomson_gazelle", new Profile(Family.HORNED, 1.066F, 0.999F, 1.051F, 0.927F)),
            Map.entry("cape_buffalo", new Profile(Family.HEAVY, 1.063F, 1.079F, 1.031F, 1.007F)),
            Map.entry("warthog", new Profile(Family.QUADRUPED, 1.028F, 1.027F, 1.032F, 1.074F)),
            Map.entry("eland", new Profile(Family.HORNED, 1.033F, 1.032F, 1.051F, 0.924F)),
            Map.entry("kudu", new Profile(Family.HORNED, 1.049F, 1.052F, 1.038F, 0.923F)),
            Map.entry("oryx", new Profile(Family.HORNED, 1.015F, 1.002F, 0.970F, 1.032F)),
            Map.entry("springbok", new Profile(Family.HORNED, 1.053F, 1.014F, 0.959F, 1.032F)),
            Map.entry("lion", new Profile(Family.FELINE, 1.084F, 1.007F, 0.997F, 0.993F)),
            Map.entry("cheetah", new Profile(Family.FELINE, 1.018F, 1.058F, 0.999F, 0.908F)),
            Map.entry("leopard", new Profile(Family.FELINE, 0.999F, 1.026F, 1.010F, 1.015F)),
            Map.entry("spotted_hyena", new Profile(Family.QUADRUPED, 1.054F, 1.046F, 1.031F, 0.982F)),
            Map.entry("african_wild_dog", new Profile(Family.CANID, 1.051F, 1.034F, 1.008F, 1.056F)),
            Map.entry("serval", new Profile(Family.FELINE, 0.987F, 0.995F, 0.974F, 1.024F)),
            Map.entry("caracal", new Profile(Family.FELINE, 1.054F, 0.972F, 1.033F, 1.076F)),
            Map.entry("bengal_tiger", new Profile(Family.FELINE, 1.044F, 1.028F, 1.067F, 0.945F)),
            Map.entry("jaguar", new Profile(Family.FELINE, 1.080F, 1.004F, 1.063F, 0.995F)),
            Map.entry("clouded_leopard", new Profile(Family.FELINE, 0.994F, 0.957F, 0.985F, 1.014F)),
            Map.entry("ocelot_cat", new Profile(Family.FELINE, 0.964F, 1.023F, 0.960F, 0.929F)),
            Map.entry("sun_bear", new Profile(Family.BEAR, 1.039F, 1.035F, 0.973F, 1.037F)),
            Map.entry("binturong", new Profile(Family.QUADRUPED, 1.023F, 1.020F, 0.955F, 1.032F)),
            Map.entry("fossa", new Profile(Family.QUADRUPED, 1.064F, 1.011F, 0.979F, 0.994F)),
            Map.entry("okapi", new Profile(Family.LONG_NECK, 1.054F, 0.991F, 1.059F, 0.945F)),
            Map.entry("tapir", new Profile(Family.QUADRUPED, 0.993F, 0.991F, 1.039F, 0.974F)),
            Map.entry("gorilla", new Profile(Family.PRIMATE, 1.022F, 0.988F, 0.998F, 1.069F)),
            Map.entry("chimpanzee", new Profile(Family.PRIMATE, 1.010F, 0.979F, 1.016F, 1.015F)),
            Map.entry("orangutan", new Profile(Family.PRIMATE, 0.995F, 1.001F, 0.998F, 0.950F)),
            Map.entry("mandrill", new Profile(Family.PRIMATE, 1.065F, 1.024F, 0.991F, 0.940F)),
            Map.entry("capybara", new Profile(Family.RODENT, 0.971F, 0.975F, 0.973F, 0.915F)),
            Map.entry("sloth", new Profile(Family.XENARTHRAN, 0.967F, 1.004F, 0.987F, 1.097F)),
            Map.entry("lemur", new Profile(Family.QUADRUPED, 0.970F, 0.998F, 0.976F, 0.935F)),
            Map.entry("howler_monkey", new Profile(Family.PRIMATE, 1.054F, 1.046F, 1.026F, 1.047F)),
            Map.entry("spider_monkey", new Profile(Family.PRIMATE, 0.998F, 1.032F, 1.025F, 1.046F)),
            Map.entry("red_river_hog", new Profile(Family.QUADRUPED, 0.968F, 0.959F, 0.991F, 0.905F)),
            Map.entry("agouti", new Profile(Family.RODENT, 1.019F, 0.948F, 1.035F, 0.901F)),
            Map.entry("white_tailed_deer", new Profile(Family.HORNED, 1.024F, 0.968F, 1.007F, 1.026F)),
            Map.entry("red_deer", new Profile(Family.HORNED, 1.069F, 0.990F, 0.973F, 0.975F)),
            Map.entry("moose", new Profile(Family.HEAVY, 1.016F, 1.009F, 1.032F, 0.965F)),
            Map.entry("red_squirrel", new Profile(Family.RODENT, 0.956F, 0.976F, 0.985F, 1.044F)),
            Map.entry("chipmunk", new Profile(Family.RODENT, 1.027F, 0.959F, 0.969F, 0.908F)),
            Map.entry("beaver", new Profile(Family.RODENT, 1.005F, 1.029F, 0.962F, 1.010F)),
            Map.entry("hedgehog", new Profile(Family.QUADRUPED, 0.955F, 0.963F, 0.967F, 1.003F)),
            Map.entry("porcupine", new Profile(Family.RODENT, 1.028F, 1.025F, 0.991F, 0.909F)),
            Map.entry("koala", new Profile(Family.QUADRUPED, 1.039F, 0.999F, 1.046F, 0.955F)),
            Map.entry("red_kangaroo", new Profile(Family.MARSUPIAL, 0.987F, 1.050F, 1.024F, 1.010F)),
            Map.entry("wallaby", new Profile(Family.MARSUPIAL, 1.053F, 1.036F, 0.973F, 1.034F)),
            Map.entry("wombat", new Profile(Family.QUADRUPED, 1.049F, 1.020F, 1.011F, 1.012F)),
            Map.entry("giant_panda", new Profile(Family.BEAR, 1.005F, 0.997F, 1.000F, 1.090F)),
            Map.entry("red_panda", new Profile(Family.BEAR, 1.037F, 1.044F, 0.999F, 0.962F)),
            Map.entry("grey_wolf", new Profile(Family.CANID, 1.044F, 0.961F, 1.046F, 1.092F)),
            Map.entry("red_fox", new Profile(Family.CANID, 1.006F, 1.027F, 0.973F, 1.072F)),
            Map.entry("brown_bear", new Profile(Family.BEAR, 1.072F, 1.015F, 0.993F, 0.903F)),
            Map.entry("black_bear", new Profile(Family.BEAR, 0.995F, 1.012F, 0.980F, 0.961F)),
            Map.entry("raccoon", new Profile(Family.QUADRUPED, 1.004F, 0.978F, 0.948F, 0.955F)),
            Map.entry("badger", new Profile(Family.QUADRUPED, 1.061F, 0.955F, 0.977F, 0.931F)),
            Map.entry("skunk", new Profile(Family.QUADRUPED, 1.003F, 1.011F, 1.011F, 0.978F)),
            Map.entry("lynx", new Profile(Family.FELINE, 1.017F, 0.961F, 0.959F, 0.949F)),
            Map.entry("wolverine", new Profile(Family.QUADRUPED, 1.037F, 0.957F, 1.049F, 0.977F)),
            Map.entry("opossum", new Profile(Family.QUADRUPED, 1.036F, 1.022F, 1.016F, 0.916F)),
            Map.entry("tasmanian_devil", new Profile(Family.QUADRUPED, 1.031F, 1.002F, 1.033F, 1.095F)),
            Map.entry("stoat", new Profile(Family.QUADRUPED, 0.980F, 0.950F, 1.038F, 1.075F)),
            Map.entry("pine_marten", new Profile(Family.QUADRUPED, 0.957F, 1.032F, 1.034F, 1.048F)),
            Map.entry("polar_bear", new Profile(Family.BEAR, 1.034F, 1.001F, 1.077F, 0.902F)),
            Map.entry("arctic_fox", new Profile(Family.CANID, 0.975F, 0.966F, 1.033F, 1.040F)),
            Map.entry("arctic_wolf", new Profile(Family.CANID, 1.001F, 1.047F, 0.994F, 1.080F)),
            Map.entry("snow_leopard", new Profile(Family.FELINE, 0.994F, 1.006F, 1.022F, 0.902F)),
            Map.entry("siberian_tiger", new Profile(Family.FELINE, 1.048F, 1.064F, 1.003F, 1.062F)),
            Map.entry("ermine", new Profile(Family.QUADRUPED, 0.952F, 1.030F, 0.999F, 1.005F)),
            Map.entry("reindeer", new Profile(Family.HORNED, 1.029F, 1.024F, 1.050F, 1.091F)),
            Map.entry("muskox", new Profile(Family.HEAVY, 1.035F, 1.016F, 0.981F, 0.997F)),
            Map.entry("arctic_hare", new Profile(Family.QUADRUPED, 0.982F, 0.949F, 0.992F, 0.925F)),
            Map.entry("lemming", new Profile(Family.RODENT, 1.028F, 0.972F, 0.979F, 1.058F)),
            Map.entry("dromedary_camel", new Profile(Family.QUADRUPED, 1.067F, 1.011F, 1.001F, 1.007F)),
            Map.entry("addax", new Profile(Family.HORNED, 1.062F, 1.044F, 1.045F, 0.912F)),
            Map.entry("jerboa", new Profile(Family.RODENT, 0.966F, 0.996F, 0.981F, 1.089F)),
            Map.entry("wild_donkey", new Profile(Family.QUADRUPED, 0.983F, 0.968F, 0.972F, 1.029F)),
            Map.entry("desert_hare", new Profile(Family.QUADRUPED, 0.990F, 1.020F, 0.947F, 1.074F)),
            Map.entry("fennec_fox", new Profile(Family.CANID, 1.000F, 0.952F, 0.975F, 1.083F)),
            Map.entry("meerkat", new Profile(Family.QUADRUPED, 0.976F, 0.942F, 0.953F, 1.090F)),
            Map.entry("sand_cat", new Profile(Family.FELINE, 1.001F, 1.038F, 0.966F, 0.913F)),
            Map.entry("coyote", new Profile(Family.CANID, 1.000F, 0.992F, 1.017F, 1.023F)),
            Map.entry("dingo", new Profile(Family.CANID, 0.984F, 1.010F, 0.996F, 0.943F)),
            Map.entry("gila_monster", new Profile(Family.QUADRUPED, 0.985F, 0.994F, 0.999F, 1.027F)),
            Map.entry("komodo_dragon", new Profile(Family.QUADRUPED, 0.980F, 1.041F, 1.026F, 1.041F)),
            Map.entry("mountain_goat", new Profile(Family.HORNED, 1.047F, 1.022F, 1.052F, 1.089F)),
            Map.entry("ibex", new Profile(Family.HORNED, 1.047F, 0.969F, 0.968F, 1.084F)),
            Map.entry("bighorn_sheep", new Profile(Family.HORNED, 1.025F, 1.049F, 1.008F, 0.950F)),
            Map.entry("yak", new Profile(Family.HEAVY, 1.082F, 1.027F, 1.066F, 0.933F)),
            Map.entry("bactrian_camel", new Profile(Family.QUADRUPED, 1.065F, 1.053F, 1.052F, 1.047F)),
            Map.entry("vicuna", new Profile(Family.HORNED, 1.063F, 0.978F, 1.050F, 0.938F)),
            Map.entry("chinchilla", new Profile(Family.RODENT, 0.965F, 0.984F, 1.020F, 0.987F)),
            Map.entry("marmot", new Profile(Family.RODENT, 1.054F, 1.018F, 0.974F, 0.920F)),
            Map.entry("takin", new Profile(Family.HORNED, 1.055F, 1.064F, 0.969F, 1.029F)),
            Map.entry("golden_eagle", new Profile(Family.BIRD, 1.053F, 1.005F, 0.973F, 0.975F)),
            Map.entry("andean_condor", new Profile(Family.BIRD, 1.032F, 0.983F, 0.968F, 1.070F)),
            Map.entry("lammergeier", new Profile(Family.BIRD, 1.049F, 1.053F, 1.027F, 0.974F)),
            Map.entry("peregrine_falcon", new Profile(Family.BIRD, 1.043F, 1.007F, 0.999F, 1.062F)),
            Map.entry("ostrich", new Profile(Family.BIRD, 1.075F, 1.030F, 1.043F, 1.076F)),
            Map.entry("emu", new Profile(Family.BIRD, 1.096F, 0.989F, 1.041F, 1.016F)),
            Map.entry("rhea", new Profile(Family.BIRD, 1.029F, 1.073F, 0.975F, 1.005F)),
            Map.entry("peacock", new Profile(Family.BIRD, 1.031F, 1.010F, 1.032F, 0.989F)),
            Map.entry("wild_turkey", new Profile(Family.BIRD, 1.030F, 0.965F, 0.956F, 1.097F)),
            Map.entry("secretary_bird", new Profile(Family.BIRD, 0.982F, 1.017F, 1.031F, 1.081F)),
            Map.entry("crowned_crane", new Profile(Family.BIRD, 0.983F, 0.974F, 0.973F, 0.965F)),
            Map.entry("pheasant", new Profile(Family.BIRD, 1.036F, 0.980F, 0.975F, 0.964F)),
            Map.entry("great_horned_owl", new Profile(Family.BIRD, 0.999F, 1.023F, 1.000F, 1.049F)),
            Map.entry("barn_owl", new Profile(Family.BIRD, 1.023F, 0.974F, 0.977F, 1.020F)),
            Map.entry("bald_eagle", new Profile(Family.BIRD, 0.981F, 0.989F, 1.019F, 0.935F)),
            Map.entry("raven", new Profile(Family.BIRD, 0.961F, 0.957F, 1.030F, 0.945F)),
            Map.entry("red_tailed_hawk", new Profile(Family.BIRD, 0.987F, 0.945F, 1.034F, 1.061F)),
            Map.entry("woodpecker", new Profile(Family.BIRD, 0.988F, 0.951F, 1.010F, 0.960F)),
            Map.entry("blue_jay", new Profile(Family.BIRD, 1.027F, 0.942F, 0.950F, 0.946F)),
            Map.entry("cardinal", new Profile(Family.BIRD, 0.967F, 0.936F, 0.986F, 0.946F)),
            Map.entry("scarlet_macaw", new Profile(Family.BIRD, 1.010F, 0.954F, 1.040F, 1.019F)),
            Map.entry("blue_macaw", new Profile(Family.BIRD, 1.016F, 0.945F, 1.010F, 1.083F)),
            Map.entry("toucan", new Profile(Family.BIRD, 1.030F, 1.024F, 0.957F, 1.087F)),
            Map.entry("cockatoo", new Profile(Family.BIRD, 1.020F, 0.944F, 1.030F, 1.052F)),
            Map.entry("hornbill", new Profile(Family.BIRD, 1.004F, 0.952F, 1.050F, 0.978F)),
            Map.entry("cassowary", new Profile(Family.BIRD, 1.001F, 1.020F, 1.004F, 0.915F)),
            Map.entry("quetzal", new Profile(Family.BIRD, 1.012F, 0.987F, 0.967F, 0.909F)),
            Map.entry("hummingbird", new Profile(Family.BIRD, 0.969F, 0.984F, 1.020F, 0.915F)),
            Map.entry("flamingo", new Profile(Family.BIRD, 0.982F, 1.053F, 1.059F, 1.056F)),
            Map.entry("pelican", new Profile(Family.BIRD, 1.035F, 1.019F, 0.983F, 1.015F)),
            Map.entry("grey_heron", new Profile(Family.BIRD, 1.017F, 0.998F, 1.058F, 0.970F)),
            Map.entry("shoebill", new Profile(Family.BIRD, 1.002F, 1.063F, 1.046F, 0.903F)),
            Map.entry("stork", new Profile(Family.BIRD, 0.982F, 0.995F, 1.056F, 1.100F)),
            Map.entry("spoonbill", new Profile(Family.BIRD, 1.044F, 1.008F, 0.972F, 0.924F)),
            Map.entry("mallard_duck", new Profile(Family.BIRD, 1.034F, 0.982F, 1.031F, 1.095F)),
            Map.entry("mute_swan", new Profile(Family.BIRD, 1.005F, 0.965F, 0.956F, 0.912F)),
            Map.entry("kingfisher", new Profile(Family.BIRD, 0.982F, 0.963F, 0.997F, 0.972F)),
            Map.entry("emperor_penguin", new Profile(Family.BIRD, 1.010F, 1.022F, 1.052F, 1.091F)),
            Map.entry("king_penguin", new Profile(Family.BIRD, 1.024F, 1.042F, 1.036F, 0.905F)),
            Map.entry("adelie_penguin", new Profile(Family.BIRD, 1.032F, 1.039F, 0.973F, 0.991F)),
            Map.entry("snowy_owl", new Profile(Family.BIRD, 0.969F, 0.965F, 1.043F, 1.063F)),
            Map.entry("puffin", new Profile(Family.BIRD, 1.049F, 1.012F, 1.002F, 0.951F)),
            Map.entry("albatross", new Profile(Family.BIRD, 0.989F, 1.058F, 0.984F, 1.051F)),
            Map.entry("saltwater_crocodile", new Profile(Family.REPTILE, 0.996F, 1.006F, 1.007F, 1.033F)),
            Map.entry("american_alligator", new Profile(Family.REPTILE, 1.060F, 1.004F, 1.038F, 1.093F)),
            Map.entry("gharial", new Profile(Family.REPTILE, 1.031F, 0.992F, 1.006F, 1.076F)),
            Map.entry("giant_salamander", new Profile(Family.REPTILE, 1.023F, 0.978F, 0.960F, 0.966F)),
            Map.entry("monitor_lizard", new Profile(Family.REPTILE, 1.044F, 1.003F, 1.031F, 1.058F)),
            Map.entry("otter", new Profile(Family.QUADRUPED, 1.018F, 0.974F, 1.019F, 0.958F)),
            Map.entry("american_bullfrog", new Profile(Family.REPTILE, 1.041F, 0.983F, 0.941F, 0.921F)),
            Map.entry("green_anaconda", new Profile(Family.SNAKE, 1.008F, 1.056F, 1.070F, 1.096F)),
            Map.entry("burmese_python", new Profile(Family.SNAKE, 1.072F, 1.009F, 1.005F, 0.931F)),
            Map.entry("cottonmouth", new Profile(Family.SNAKE, 1.003F, 1.033F, 0.986F, 0.914F)),
            Map.entry("king_cobra", new Profile(Family.SNAKE, 0.991F, 1.055F, 1.005F, 1.088F)),
            Map.entry("boa_constrictor", new Profile(Family.SNAKE, 1.060F, 1.000F, 1.003F, 1.053F)),
            Map.entry("green_tree_python", new Profile(Family.SNAKE, 1.053F, 0.973F, 0.952F, 0.950F)),
            Map.entry("coral_snake", new Profile(Family.SNAKE, 0.984F, 0.975F, 0.999F, 0.976F)),
            Map.entry("bushmaster", new Profile(Family.SNAKE, 1.063F, 1.049F, 1.037F, 1.006F)),
            Map.entry("rattlesnake", new Profile(Family.SNAKE, 0.979F, 0.983F, 0.957F, 0.956F)),
            Map.entry("black_mamba", new Profile(Family.SNAKE, 1.046F, 1.024F, 0.989F, 0.976F)),
            Map.entry("horned_viper", new Profile(Family.SNAKE, 1.014F, 0.988F, 0.989F, 0.920F)),
            Map.entry("gopher_snake", new Profile(Family.SNAKE, 0.998F, 0.970F, 1.053F, 1.046F)),
            Map.entry("great_white_shark", new Profile(Family.AQUATIC, 1.026F, 1.074F, 1.039F, 1.099F)),
            Map.entry("hammerhead_shark", new Profile(Family.AQUATIC, 1.025F, 1.016F, 1.011F, 1.022F)),
            Map.entry("whale_shark", new Profile(Family.AQUATIC, 1.122F, 1.048F, 1.086F, 1.000F)),
            Map.entry("tiger_shark", new Profile(Family.AQUATIC, 1.077F, 0.992F, 1.030F, 0.978F)),
            Map.entry("orca", new Profile(Family.AQUATIC, 1.105F, 1.087F, 1.010F, 0.975F)),
            Map.entry("bottlenose_dolphin", new Profile(Family.AQUATIC, 1.065F, 1.015F, 1.027F, 1.038F)),
            Map.entry("blue_whale", new Profile(Family.AQUATIC, 1.117F, 1.101F, 1.100F, 0.995F)),
            Map.entry("humpback_whale", new Profile(Family.AQUATIC, 1.088F, 1.116F, 1.064F, 0.975F)),
            Map.entry("sperm_whale", new Profile(Family.AQUATIC, 1.111F, 1.083F, 1.037F, 1.059F)),
            Map.entry("beluga", new Profile(Family.AQUATIC, 1.082F, 1.013F, 1.013F, 0.947F)),
            Map.entry("narwhal", new Profile(Family.AQUATIC, 1.076F, 1.069F, 1.033F, 1.065F)),
            Map.entry("manta_ray", new Profile(Family.AQUATIC, 1.002F, 1.032F, 1.049F, 1.062F)),
            Map.entry("swordfish", new Profile(Family.AQUATIC, 1.058F, 1.067F, 1.027F, 1.055F)),
            Map.entry("bluefin_tuna", new Profile(Family.AQUATIC, 0.987F, 1.015F, 1.028F, 0.985F)),
            Map.entry("barracuda", new Profile(Family.AQUATIC, 1.066F, 1.001F, 0.981F, 1.040F)),
            Map.entry("clownfish", new Profile(Family.AQUATIC, 1.027F, 0.943F, 0.939F, 1.063F)),
            Map.entry("blue_tang", new Profile(Family.AQUATIC, 0.992F, 1.007F, 0.947F, 0.932F)),
            Map.entry("lionfish", new Profile(Family.AQUATIC, 1.049F, 0.946F, 0.951F, 0.997F)),
            Map.entry("moray_eel", new Profile(Family.AQUATIC, 1.033F, 0.989F, 1.019F, 1.095F)),
            Map.entry("ocean_sunfish", new Profile(Family.AQUATIC, 1.018F, 1.060F, 1.037F, 1.069F)),
            Map.entry("harbor_seal", new Profile(Family.AQUATIC, 0.989F, 0.991F, 0.971F, 0.909F)),
            Map.entry("sea_lion", new Profile(Family.AQUATIC, 1.012F, 1.055F, 0.969F, 0.980F)),
            Map.entry("walrus", new Profile(Family.AQUATIC, 1.058F, 1.032F, 0.981F, 0.955F)),
            Map.entry("honey_badger", new Profile(Family.QUADRUPED, 0.970F, 1.011F, 0.991F, 1.068F)),
            Map.entry("aardvark", new Profile(Family.QUADRUPED, 1.053F, 1.017F, 0.968F, 1.044F)),
            Map.entry("pangolin", new Profile(Family.XENARTHRAN, 1.056F, 1.011F, 1.031F, 0.908F)),
            Map.entry("american_bison", new Profile(Family.HEAVY, 1.071F, 1.071F, 1.059F, 1.080F)),
            Map.entry("saiga", new Profile(Family.HORNED, 1.055F, 1.008F, 1.021F, 0.993F)),
            Map.entry("giant_anteater", new Profile(Family.XENARTHRAN, 1.064F, 1.027F, 1.027F, 0.982F)),
            Map.entry("salmon_shoal", new Profile(Family.AQUATIC, 0.985F, 0.993F, 1.028F, 0.949F)),
            Map.entry("northern_pike", new Profile(Family.AQUATIC, 1.026F, 1.019F, 1.022F, 0.979F)),
            Map.entry("piranha", new Profile(Family.AQUATIC, 0.986F, 0.941F, 0.979F, 0.989F)),
            Map.entry("arapaima", new Profile(Family.AQUATIC, 1.063F, 1.064F, 1.014F, 1.031F)),
            Map.entry("sturgeon", new Profile(Family.AQUATIC, 1.073F, 0.996F, 1.033F, 1.014F)),
            Map.entry("catfish", new Profile(Family.AQUATIC, 1.029F, 0.961F, 1.004F, 1.095F)),
            Map.entry("river_dolphin", new Profile(Family.AQUATIC, 1.040F, 1.036F, 1.025F, 1.079F)),
            Map.entry("electric_eel", new Profile(Family.AQUATIC, 1.007F, 1.004F, 0.991F, 0.914F)),
            Map.entry("koi", new Profile(Family.AQUATIC, 1.034F, 1.039F, 1.002F, 0.916F)),
            Map.entry("manatee", new Profile(Family.AQUATIC, 1.081F, 1.025F, 1.042F, 1.071F))
    );

    private SpeciesGeometryProfiles() {}

    static Profile forSpecies(String id) {
        Profile profile = PROFILES.get(id);
        if (profile == null) {
            throw new IllegalArgumentException("No geometry profile for registered species " + id);
        }
        return profile;
    }

    static LayerDefinition createLayerDefinition(String id) {
        return switch (id) {
            case "giraffe" -> WildhavenClient.mesh(Species.byId("giraffe"));
            case "zebra" -> WildhavenClient.mesh(Species.byId("zebra"));
            case "african_elephant" -> WildhavenClient.mesh(Species.byId("african_elephant"));
            case "white_rhino" -> WildhavenClient.mesh(Species.byId("white_rhino"));
            case "hippo" -> WildhavenClient.mesh(Species.byId("hippo"));
            case "wildebeest" -> WildhavenClient.mesh(Species.byId("wildebeest"));
            case "impala" -> WildhavenClient.mesh(Species.byId("impala"));
            case "thomson_gazelle" -> WildhavenClient.mesh(Species.byId("thomson_gazelle"));
            case "cape_buffalo" -> WildhavenClient.mesh(Species.byId("cape_buffalo"));
            case "warthog" -> WildhavenClient.mesh(Species.byId("warthog"));
            case "eland" -> WildhavenClient.mesh(Species.byId("eland"));
            case "kudu" -> WildhavenClient.mesh(Species.byId("kudu"));
            case "oryx" -> WildhavenClient.mesh(Species.byId("oryx"));
            case "springbok" -> WildhavenClient.mesh(Species.byId("springbok"));
            case "lion" -> WildhavenClient.mesh(Species.byId("lion"));
            case "cheetah" -> WildhavenClient.mesh(Species.byId("cheetah"));
            case "leopard" -> WildhavenClient.mesh(Species.byId("leopard"));
            case "spotted_hyena" -> WildhavenClient.mesh(Species.byId("spotted_hyena"));
            case "african_wild_dog" -> WildhavenClient.mesh(Species.byId("african_wild_dog"));
            case "serval" -> WildhavenClient.mesh(Species.byId("serval"));
            case "caracal" -> WildhavenClient.mesh(Species.byId("caracal"));
            case "bengal_tiger" -> WildhavenClient.mesh(Species.byId("bengal_tiger"));
            case "jaguar" -> WildhavenClient.mesh(Species.byId("jaguar"));
            case "clouded_leopard" -> WildhavenClient.mesh(Species.byId("clouded_leopard"));
            case "ocelot_cat" -> WildhavenClient.mesh(Species.byId("ocelot_cat"));
            case "sun_bear" -> WildhavenClient.mesh(Species.byId("sun_bear"));
            case "binturong" -> WildhavenClient.mesh(Species.byId("binturong"));
            case "fossa" -> WildhavenClient.mesh(Species.byId("fossa"));
            case "okapi" -> WildhavenClient.mesh(Species.byId("okapi"));
            case "tapir" -> WildhavenClient.mesh(Species.byId("tapir"));
            case "gorilla" -> WildhavenClient.mesh(Species.byId("gorilla"));
            case "chimpanzee" -> WildhavenClient.mesh(Species.byId("chimpanzee"));
            case "orangutan" -> WildhavenClient.mesh(Species.byId("orangutan"));
            case "mandrill" -> WildhavenClient.mesh(Species.byId("mandrill"));
            case "capybara" -> WildhavenClient.mesh(Species.byId("capybara"));
            case "sloth" -> WildhavenClient.mesh(Species.byId("sloth"));
            case "lemur" -> WildhavenClient.mesh(Species.byId("lemur"));
            case "howler_monkey" -> WildhavenClient.mesh(Species.byId("howler_monkey"));
            case "spider_monkey" -> WildhavenClient.mesh(Species.byId("spider_monkey"));
            case "red_river_hog" -> WildhavenClient.mesh(Species.byId("red_river_hog"));
            case "agouti" -> WildhavenClient.mesh(Species.byId("agouti"));
            case "white_tailed_deer" -> WildhavenClient.mesh(Species.byId("white_tailed_deer"));
            case "red_deer" -> WildhavenClient.mesh(Species.byId("red_deer"));
            case "moose" -> WildhavenClient.mesh(Species.byId("moose"));
            case "red_squirrel" -> WildhavenClient.mesh(Species.byId("red_squirrel"));
            case "chipmunk" -> WildhavenClient.mesh(Species.byId("chipmunk"));
            case "beaver" -> WildhavenClient.mesh(Species.byId("beaver"));
            case "hedgehog" -> WildhavenClient.mesh(Species.byId("hedgehog"));
            case "porcupine" -> WildhavenClient.mesh(Species.byId("porcupine"));
            case "koala" -> WildhavenClient.mesh(Species.byId("koala"));
            case "red_kangaroo" -> WildhavenClient.mesh(Species.byId("red_kangaroo"));
            case "wallaby" -> WildhavenClient.mesh(Species.byId("wallaby"));
            case "wombat" -> WildhavenClient.mesh(Species.byId("wombat"));
            case "giant_panda" -> WildhavenClient.mesh(Species.byId("giant_panda"));
            case "red_panda" -> WildhavenClient.mesh(Species.byId("red_panda"));
            case "grey_wolf" -> WildhavenClient.mesh(Species.byId("grey_wolf"));
            case "red_fox" -> WildhavenClient.mesh(Species.byId("red_fox"));
            case "brown_bear" -> WildhavenClient.mesh(Species.byId("brown_bear"));
            case "black_bear" -> WildhavenClient.mesh(Species.byId("black_bear"));
            case "raccoon" -> WildhavenClient.mesh(Species.byId("raccoon"));
            case "badger" -> WildhavenClient.mesh(Species.byId("badger"));
            case "skunk" -> WildhavenClient.mesh(Species.byId("skunk"));
            case "lynx" -> WildhavenClient.mesh(Species.byId("lynx"));
            case "wolverine" -> WildhavenClient.mesh(Species.byId("wolverine"));
            case "opossum" -> WildhavenClient.mesh(Species.byId("opossum"));
            case "tasmanian_devil" -> WildhavenClient.mesh(Species.byId("tasmanian_devil"));
            case "stoat" -> WildhavenClient.mesh(Species.byId("stoat"));
            case "pine_marten" -> WildhavenClient.mesh(Species.byId("pine_marten"));
            case "polar_bear" -> WildhavenClient.mesh(Species.byId("polar_bear"));
            case "arctic_fox" -> WildhavenClient.mesh(Species.byId("arctic_fox"));
            case "arctic_wolf" -> WildhavenClient.mesh(Species.byId("arctic_wolf"));
            case "snow_leopard" -> WildhavenClient.mesh(Species.byId("snow_leopard"));
            case "siberian_tiger" -> WildhavenClient.mesh(Species.byId("siberian_tiger"));
            case "ermine" -> WildhavenClient.mesh(Species.byId("ermine"));
            case "reindeer" -> WildhavenClient.mesh(Species.byId("reindeer"));
            case "muskox" -> WildhavenClient.mesh(Species.byId("muskox"));
            case "arctic_hare" -> WildhavenClient.mesh(Species.byId("arctic_hare"));
            case "lemming" -> WildhavenClient.mesh(Species.byId("lemming"));
            case "dromedary_camel" -> WildhavenClient.mesh(Species.byId("dromedary_camel"));
            case "addax" -> WildhavenClient.mesh(Species.byId("addax"));
            case "jerboa" -> WildhavenClient.mesh(Species.byId("jerboa"));
            case "wild_donkey" -> WildhavenClient.mesh(Species.byId("wild_donkey"));
            case "desert_hare" -> WildhavenClient.mesh(Species.byId("desert_hare"));
            case "fennec_fox" -> WildhavenClient.mesh(Species.byId("fennec_fox"));
            case "meerkat" -> WildhavenClient.mesh(Species.byId("meerkat"));
            case "sand_cat" -> WildhavenClient.mesh(Species.byId("sand_cat"));
            case "coyote" -> WildhavenClient.mesh(Species.byId("coyote"));
            case "dingo" -> WildhavenClient.mesh(Species.byId("dingo"));
            case "gila_monster" -> WildhavenClient.mesh(Species.byId("gila_monster"));
            case "komodo_dragon" -> WildhavenClient.mesh(Species.byId("komodo_dragon"));
            case "mountain_goat" -> WildhavenClient.mesh(Species.byId("mountain_goat"));
            case "ibex" -> WildhavenClient.mesh(Species.byId("ibex"));
            case "bighorn_sheep" -> WildhavenClient.mesh(Species.byId("bighorn_sheep"));
            case "yak" -> WildhavenClient.mesh(Species.byId("yak"));
            case "bactrian_camel" -> WildhavenClient.mesh(Species.byId("bactrian_camel"));
            case "vicuna" -> WildhavenClient.mesh(Species.byId("vicuna"));
            case "chinchilla" -> WildhavenClient.mesh(Species.byId("chinchilla"));
            case "marmot" -> WildhavenClient.mesh(Species.byId("marmot"));
            case "takin" -> WildhavenClient.mesh(Species.byId("takin"));
            case "golden_eagle" -> WildhavenClient.mesh(Species.byId("golden_eagle"));
            case "andean_condor" -> WildhavenClient.mesh(Species.byId("andean_condor"));
            case "lammergeier" -> WildhavenClient.mesh(Species.byId("lammergeier"));
            case "peregrine_falcon" -> WildhavenClient.mesh(Species.byId("peregrine_falcon"));
            case "ostrich" -> WildhavenClient.mesh(Species.byId("ostrich"));
            case "emu" -> WildhavenClient.mesh(Species.byId("emu"));
            case "rhea" -> WildhavenClient.mesh(Species.byId("rhea"));
            case "peacock" -> WildhavenClient.mesh(Species.byId("peacock"));
            case "wild_turkey" -> WildhavenClient.mesh(Species.byId("wild_turkey"));
            case "secretary_bird" -> WildhavenClient.mesh(Species.byId("secretary_bird"));
            case "crowned_crane" -> WildhavenClient.mesh(Species.byId("crowned_crane"));
            case "pheasant" -> WildhavenClient.mesh(Species.byId("pheasant"));
            case "great_horned_owl" -> WildhavenClient.mesh(Species.byId("great_horned_owl"));
            case "barn_owl" -> WildhavenClient.mesh(Species.byId("barn_owl"));
            case "bald_eagle" -> WildhavenClient.mesh(Species.byId("bald_eagle"));
            case "raven" -> WildhavenClient.mesh(Species.byId("raven"));
            case "red_tailed_hawk" -> WildhavenClient.mesh(Species.byId("red_tailed_hawk"));
            case "woodpecker" -> WildhavenClient.mesh(Species.byId("woodpecker"));
            case "blue_jay" -> WildhavenClient.mesh(Species.byId("blue_jay"));
            case "cardinal" -> WildhavenClient.mesh(Species.byId("cardinal"));
            case "scarlet_macaw" -> WildhavenClient.mesh(Species.byId("scarlet_macaw"));
            case "blue_macaw" -> WildhavenClient.mesh(Species.byId("blue_macaw"));
            case "toucan" -> WildhavenClient.mesh(Species.byId("toucan"));
            case "cockatoo" -> WildhavenClient.mesh(Species.byId("cockatoo"));
            case "hornbill" -> WildhavenClient.mesh(Species.byId("hornbill"));
            case "cassowary" -> WildhavenClient.mesh(Species.byId("cassowary"));
            case "quetzal" -> WildhavenClient.mesh(Species.byId("quetzal"));
            case "hummingbird" -> WildhavenClient.mesh(Species.byId("hummingbird"));
            case "flamingo" -> WildhavenClient.mesh(Species.byId("flamingo"));
            case "pelican" -> WildhavenClient.mesh(Species.byId("pelican"));
            case "grey_heron" -> WildhavenClient.mesh(Species.byId("grey_heron"));
            case "shoebill" -> WildhavenClient.mesh(Species.byId("shoebill"));
            case "stork" -> WildhavenClient.mesh(Species.byId("stork"));
            case "spoonbill" -> WildhavenClient.mesh(Species.byId("spoonbill"));
            case "mallard_duck" -> WildhavenClient.mesh(Species.byId("mallard_duck"));
            case "mute_swan" -> WildhavenClient.mesh(Species.byId("mute_swan"));
            case "kingfisher" -> WildhavenClient.mesh(Species.byId("kingfisher"));
            case "emperor_penguin" -> WildhavenClient.mesh(Species.byId("emperor_penguin"));
            case "king_penguin" -> WildhavenClient.mesh(Species.byId("king_penguin"));
            case "adelie_penguin" -> WildhavenClient.mesh(Species.byId("adelie_penguin"));
            case "snowy_owl" -> WildhavenClient.mesh(Species.byId("snowy_owl"));
            case "puffin" -> WildhavenClient.mesh(Species.byId("puffin"));
            case "albatross" -> WildhavenClient.mesh(Species.byId("albatross"));
            case "saltwater_crocodile" -> WildhavenClient.mesh(Species.byId("saltwater_crocodile"));
            case "american_alligator" -> WildhavenClient.mesh(Species.byId("american_alligator"));
            case "gharial" -> WildhavenClient.mesh(Species.byId("gharial"));
            case "giant_salamander" -> WildhavenClient.mesh(Species.byId("giant_salamander"));
            case "monitor_lizard" -> WildhavenClient.mesh(Species.byId("monitor_lizard"));
            case "otter" -> WildhavenClient.mesh(Species.byId("otter"));
            case "american_bullfrog" -> WildhavenClient.mesh(Species.byId("american_bullfrog"));
            case "green_anaconda" -> WildhavenClient.mesh(Species.byId("green_anaconda"));
            case "burmese_python" -> WildhavenClient.mesh(Species.byId("burmese_python"));
            case "cottonmouth" -> WildhavenClient.mesh(Species.byId("cottonmouth"));
            case "king_cobra" -> WildhavenClient.mesh(Species.byId("king_cobra"));
            case "boa_constrictor" -> WildhavenClient.mesh(Species.byId("boa_constrictor"));
            case "green_tree_python" -> WildhavenClient.mesh(Species.byId("green_tree_python"));
            case "coral_snake" -> WildhavenClient.mesh(Species.byId("coral_snake"));
            case "bushmaster" -> WildhavenClient.mesh(Species.byId("bushmaster"));
            case "rattlesnake" -> WildhavenClient.mesh(Species.byId("rattlesnake"));
            case "black_mamba" -> WildhavenClient.mesh(Species.byId("black_mamba"));
            case "horned_viper" -> WildhavenClient.mesh(Species.byId("horned_viper"));
            case "gopher_snake" -> WildhavenClient.mesh(Species.byId("gopher_snake"));
            case "great_white_shark" -> WildhavenClient.mesh(Species.byId("great_white_shark"));
            case "hammerhead_shark" -> WildhavenClient.mesh(Species.byId("hammerhead_shark"));
            case "whale_shark" -> WildhavenClient.mesh(Species.byId("whale_shark"));
            case "tiger_shark" -> WildhavenClient.mesh(Species.byId("tiger_shark"));
            case "orca" -> WildhavenClient.mesh(Species.byId("orca"));
            case "bottlenose_dolphin" -> WildhavenClient.mesh(Species.byId("bottlenose_dolphin"));
            case "blue_whale" -> WildhavenClient.mesh(Species.byId("blue_whale"));
            case "humpback_whale" -> WildhavenClient.mesh(Species.byId("humpback_whale"));
            case "sperm_whale" -> WildhavenClient.mesh(Species.byId("sperm_whale"));
            case "beluga" -> WildhavenClient.mesh(Species.byId("beluga"));
            case "narwhal" -> WildhavenClient.mesh(Species.byId("narwhal"));
            case "manta_ray" -> WildhavenClient.mesh(Species.byId("manta_ray"));
            case "swordfish" -> WildhavenClient.mesh(Species.byId("swordfish"));
            case "bluefin_tuna" -> WildhavenClient.mesh(Species.byId("bluefin_tuna"));
            case "barracuda" -> WildhavenClient.mesh(Species.byId("barracuda"));
            case "clownfish" -> WildhavenClient.mesh(Species.byId("clownfish"));
            case "blue_tang" -> WildhavenClient.mesh(Species.byId("blue_tang"));
            case "lionfish" -> WildhavenClient.mesh(Species.byId("lionfish"));
            case "moray_eel" -> WildhavenClient.mesh(Species.byId("moray_eel"));
            case "ocean_sunfish" -> WildhavenClient.mesh(Species.byId("ocean_sunfish"));
            case "harbor_seal" -> WildhavenClient.mesh(Species.byId("harbor_seal"));
            case "sea_lion" -> WildhavenClient.mesh(Species.byId("sea_lion"));
            case "walrus" -> WildhavenClient.mesh(Species.byId("walrus"));
            case "honey_badger" -> WildhavenClient.mesh(Species.byId("honey_badger"));
            case "aardvark" -> WildhavenClient.mesh(Species.byId("aardvark"));
            case "pangolin" -> WildhavenClient.mesh(Species.byId("pangolin"));
            case "american_bison" -> WildhavenClient.mesh(Species.byId("american_bison"));
            case "saiga" -> WildhavenClient.mesh(Species.byId("saiga"));
            case "giant_anteater" -> WildhavenClient.mesh(Species.byId("giant_anteater"));
            case "salmon_shoal" -> WildhavenClient.mesh(Species.byId("salmon_shoal"));
            case "northern_pike" -> WildhavenClient.mesh(Species.byId("northern_pike"));
            case "piranha" -> WildhavenClient.mesh(Species.byId("piranha"));
            case "arapaima" -> WildhavenClient.mesh(Species.byId("arapaima"));
            case "sturgeon" -> WildhavenClient.mesh(Species.byId("sturgeon"));
            case "catfish" -> WildhavenClient.mesh(Species.byId("catfish"));
            case "river_dolphin" -> WildhavenClient.mesh(Species.byId("river_dolphin"));
            case "electric_eel" -> WildhavenClient.mesh(Species.byId("electric_eel"));
            case "koi" -> WildhavenClient.mesh(Species.byId("koi"));
            case "manatee" -> WildhavenClient.mesh(Species.byId("manatee"));
            default -> throw new IllegalArgumentException("No model layer for registered species " + id);
        };
    }

    static int profileCount() {
        return PROFILES.size();
    }
}
