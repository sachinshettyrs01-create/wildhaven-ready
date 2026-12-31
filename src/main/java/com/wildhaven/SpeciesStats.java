package com.wildhaven;

import java.util.Set;

public class SpeciesStats {
    public record Stats(int hearts, double attackDamage, double armor, String strengthTier,
                        boolean rideable, String socialType, String babyCare, String reproduction) {}

    public static Stats of(String id, Species s) {
        int hearts = calculateIrlHearts(id, s);
        double damage = calculateIrlDamage(id, s);
        double armor = calculateIrlArmor(id);
        String tier = hearts >= 50 ? "Apex Titan"
                : hearts >= 30 ? "Heavyweight"
                : hearts >= 16 ? "Strong"
                : hearts >= 8 ? "Medium"
                : "Fragile";
        boolean rideable = isRideable(id);
        String social = getSocialType(id);
        String babyCare = getBabyCare(id);
        String repro = isEggLayer(id)
                ? "Egg-Laying (Incubate in nest/water)"
                : "Live Birth (Feed parents)";
        return new Stats(hearts, damage, armor, tier, rideable, social, babyCare, repro);
    }

    public static int calculateIrlHearts(String id, Species s) {
        if (id.equals("blue_whale")) return 100;
        if (id.equals("humpback_whale") || id.equals("sperm_whale")) return 85;
        if (id.equals("orca") || id.equals("whale_shark")) return 75;
        if (id.equals("african_elephant")) return 70;
        if (id.endsWith("_elephant") || id.equals("woolly_mammoth")
                || id.equals("straight_tusked_elephant") || id.equals("stegodon")) return 62;
        if (id.endsWith("_rhino")) return 58;
        if (id.equals("hippo")) return 55;
        if (id.equals("giraffe")) return 48;
        if (id.equals("polar_bear") || id.equals("brown_bear") || id.equals("walrus")) return 44;
        if (id.equals("saltwater_crocodile") || id.equals("american_bison")
                || id.equals("cape_buffalo")) return 40;
        if (id.endsWith("_bear") || id.equals("gorilla") || id.equals("moose")
                || id.equals("yak") || id.equals("muskox") || id.equals("american_alligator")
                || id.equals("gharial")) return 35;
        if (id.equals("siberian_tiger") || id.equals("bengal_tiger") || id.equals("lion")
                || id.equals("great_white_shark") || id.equals("tiger_shark")) return 30;
        if (id.equals("lioness") || id.equals("jaguar") || id.equals("komodo_dragon")
                || id.equals("elk") || id.equals("anaconda")) return 25;
        if (id.equals("leopard") || id.equals("snow_leopard") || id.equals("cheetah")
                || id.equals("hammerhead_shark") || id.equals("giant_panda")) return 22;
        if (id.contains("horse") || id.contains("zebra") || id.contains("camel")
                || id.equals("reindeer") || id.equals("red_deer") || id.equals("ostrich")
                || id.equals("cassowary")) return 20;
        if (id.contains("wolf") || id.equals("hyena") || id.equals("wolverine")
                || id.equals("wild_boar") || id.equals("warthog") || id.equals("bighorn_sheep")
                || id.equals("ibex") || id.equals("markhor")) return 15;
        if (id.equals("chimpanzee") || id.equals("orangutan") || id.equals("baboon")
                || id.equals("mandrill") || id.equals("red_kangaroo") || id.equals("capybara")
                || id.equals("honey_badger")) return 13;
        if (id.contains("eagle") || id.contains("condor") || id.contains("vulture")
                || id.contains("owl") || id.contains("falcon") || id.contains("hawk")) return 11;
        if (id.contains("fox") || id.equals("ocelot") || id.equals("lynx") || id.equals("bobcat")
                || id.equals("caracal") || id.equals("serval") || id.equals("badger")
                || id.equals("raccoon") || id.equals("koala")) return 8;
        if (id.contains("cobra") || id.contains("python") || id.contains("boa")
                || id.contains("rattlesnake") || id.contains("turtle") || id.equals("penguin")
                || id.equals("flamingo")) return 7;
        if (s.size() < 0.45F) return 3;
        return Math.max(4, Math.min(10, (int) (4 + 8 * s.size())));
    }

    public static double calculateIrlDamage(String id, Species s) {
        int hearts = calculateIrlHearts(id, s);
        if (!s.carnivore() && !Set.of("hippo", "cape_buffalo", "african_buffalo",
                "american_bison", "moose", "cassowary", "wild_boar", "warthog").contains(id)
                && !id.endsWith("_rhino") && !id.endsWith("_elephant")) {
            return 2.0D;
        }
        return Math.max(3.0D, Math.round(hearts * 0.28D));
    }

    public static double calculateIrlArmor(String id) {
        if (id.endsWith("_rhino") || id.contains("croc") || id.contains("alligator")
                || id.contains("turtle") || id.equals("armadillo") || id.equals("pangolin")) return 8.0D;
        if (id.endsWith("_elephant") || id.equals("woolly_mammoth")
                || id.equals("hippo") || id.equals("american_bison") || id.equals("cape_buffalo")
                || id.endsWith("_bear") || id.equals("muskox") || id.equals("yak")) return 5.0D;
        return 0.0D;
    }

    public static boolean isRideable(String id) {
        return (id.contains("whale") && !id.equals("whale_shark")) || id.equals("orca")
                || id.contains("dolphin") || id.equals("beluga") || id.equals("narwhal")
                || id.endsWith("_bear") || id.endsWith("_rhino") || id.contains("camel")
                || id.endsWith("_elephant") || id.equals("woolly_mammoth")
                || id.equals("lion") || id.equals("lioness") || id.endsWith("_tiger")
                || id.equals("jaguar") || id.equals("hippo") || id.equals("giraffe")
                || id.contains("horse") || id.contains("zebra") || id.equals("donkey")
                || id.equals("mule") || id.equals("moose") || id.equals("elk")
                || Set.of("yak", "american_bison", "cape_buffalo", "african_buffalo",
                        "ostrich", "reindeer", "giant_tortoise").contains(id);
    }

    public static String getSocialType(String id) {
        if (Set.of("lion", "grey_wolf", "arctic_wolf", "african_wild_dog",
                "orca", "spotted_hyena", "dingo", "coyote").contains(id)) return "Pack / Pride";
        if (id.contains("fox") || Set.of("gibbon", "swan", "bald_eagle", "beaver",
                "porcupine", "hornbill").contains(id)) return "Mated Pair";
        if (id.endsWith("_elephant") || id.equals("giraffe")
                || id.contains("zebra") || id.contains("horse") || id.contains("deer")
                || id.equals("elk") || id.equals("reindeer") || id.equals("american_bison")
                || id.equals("cape_buffalo") || id.equals("flamingo") || id.contains("penguin")
                || id.contains("dolphin") || id.equals("chimpanzee") || id.equals("gorilla")
                || id.equals("red_kangaroo") || id.equals("wildebeest") || id.equals("impala")
                || id.equals("springbok") || id.equals("moose") || id.equals("bighorn_sheep")
                || id.equals("mountain_goat")) return "Herd / Troop / Flock";
        return "Solitary";
    }

    public static String getBabyCare(String id) {
        if (Set.of("red_kangaroo", "koala", "wombat", "opossum", "tasmanian_devil")
                .contains(id)) return "Rides inside mother's pouch";
        if (Set.of("chimpanzee", "bonobo", "gorilla", "orangutan", "baboon", "mandrill",
                "capuchin", "spider_monkey", "ring_tailed_lemur", "sloth")
                .contains(id)) return "Clings to mother's back";
        return "Follows & mimics mother";
    }

    public static boolean isEggLayer(String id) {
        if (id.equals("platypus") || id.equals("echidna")) return true;
        return id.contains("eagle") || id.contains("owl") || id.contains("hawk")
                || id.contains("falcon") || id.contains("duck") || id.contains("swan")
                || id.contains("goose") || id.contains("penguin") || id.contains("flamingo")
                || id.contains("macaw") || id.contains("toucan") || id.contains("peacock")
                || id.contains("ostrich") || id.contains("emu") || id.contains("cassowary")
                || id.contains("croc") || id.contains("alligator") || id.contains("gharial")
                || id.contains("turtle") || id.contains("snake") || id.contains("cobra")
                || id.contains("python") || id.contains("boa") || id.contains("frog")
                || id.equals("axolotl") || id.contains("shark") || id.contains("fish")
                || id.contains("salmon") || id.contains("trout") || id.contains("tuna")
                || id.contains("beetle") || id.contains("mantis") || id.contains("butterfly")
                || id.contains("scorpion") || id.contains("tarantula") || id.contains("crab")
                || id.contains("lobster") || id.contains("octopus") || id.contains("squid");
    }
}
