import re
d='src/main/java/com/wildhaven/'
ids=re.findall(r'new Species\("(\w+)"',open(d+'Species.java').read())
G={
'WHEAT CARROT':'zebra wild_donkey white_rhino wildebeest cape_buffalo eland oryx springbok impala thomson_gazelle addax saiga american_bison yak muskox takin bighorn_sheep ibex mountain_goat vicuna red_kangaroo wallaby wombat',
'APPLE CARROT':'red_deer white_tailed_deer moose reindeer elephant_x tapir beaver marmot chinchilla arctic_hare desert_hare',
'ACACIA_LEAVES APPLE':'giraffe okapi kudu koala sloth',
'MELON_SLICE SUGAR_CANE':'african_elephant hippo',
'MELON_SLICE APPLE':'gorilla chimpanzee orangutan mandrill spider_monkey howler_monkey lemur capybara agouti toucan hornbill cassowary quetzal',
'BAMBOO':'giant_panda red_panda',
'CACTUS WHEAT':'dromedary_camel bactrian_camel',
'BEEF MUTTON':'lion cheetah leopard jaguar bengal_tiger siberian_tiger snow_leopard clouded_leopard spotted_hyena african_wild_dog grey_wolf arctic_wolf dingo coyote komodo_dragon wolverine tasmanian_devil golden_eagle andean_condor lammergeier saltwater_crocodile american_alligator',
'CHICKEN RABBIT':'serval caracal ocelot_cat sand_cat lynx fossa red_fox arctic_fox fennec_fox stoat ermine pine_marten peregrine_falcon great_horned_owl barn_owl snowy_owl red_tailed_hawk secretary_bird green_anaconda burmese_python boa_constrictor green_tree_python rattlesnake horned_viper gopher_snake king_cobra black_mamba coral_snake bushmaster cottonmouth',
'SALMON COD':'brown_bear polar_bear black_bear bald_eagle otter emperor_penguin king_penguin adelie_penguin puffin albatross pelican grey_heron shoebill stork spoonbill kingfisher gharial great_white_shark hammerhead_shark tiger_shark orca bottlenose_dolphin beluga narwhal swordfish bluefin_tuna barracuda harbor_seal sea_lion walrus river_dolphin northern_pike arapaima',
'INK_SAC SALMON':'sperm_whale ocean_sunfish',
'KELP SEAGRASS':'manatee whale_shark blue_whale humpback_whale manta_ray blue_tang',
'COD TROPICAL_FISH':'piranha lionfish moray_eel electric_eel salmon_shoal',
'WHEAT_SEEDS BREAD':'koi catfish sturgeon clownfish mallard_duck mute_swan flamingo crowned_crane ostrich emu rhea peacock wild_turkey pheasant',
'MELON_SEEDS PUMPKIN_SEEDS':'scarlet_macaw blue_macaw cockatoo cardinal blue_jay red_squirrel chipmunk lemming jerboa',
'SPIDER_EYE EGG':'aardvark pangolin giant_anteater meerkat hedgehog giant_salamander monitor_lizard gila_monster american_bullfrog woodpecker raven opossum skunk',
'SWEET_BERRIES':'sun_bear binturong raccoon porcupine',
'HONEYCOMB':'honey_badger hummingbird',
'POTATO CARROT':'warthog red_river_hog badger',
}
food={}
for f,v in G.items():
    for i in v.split():
        if i in ids: assert i not in food,i; food[i]=f
print('missing',[i for i in ids if i not in food])
hard=set('lion cheetah leopard jaguar bengal_tiger siberian_tiger snow_leopard spotted_hyena grey_wolf polar_bear brown_bear black_bear wolverine tasmanian_devil cape_buffalo hippo white_rhino honey_badger saltwater_crocodile american_alligator komodo_dragon king_cobra black_mamba green_anaconda rattlesnake bushmaster great_white_shark tiger_shark orca'.split())
easy=set('capybara bottlenose_dolphin beluga manatee koi mallard_duck sloth giant_panda raven sea_lion wild_donkey'.split())
shy=set('impala thomson_gazelle springbok red_deer white_tailed_deer okapi arctic_hare desert_hare red_squirrel chipmunk jerboa lemming hummingbird quetzal pangolin hedgehog red_panda fennec_fox sand_cat grey_heron kingfisher'.split())
rows=[]
for i in ids:
    items=', '.join('Items.'+x for x in food[i].split())
    c=6 if i in hard else 2 if i in easy else 3
    rows.append(f'        Map.entry("{i}", new Rule({c}, {str(i in shy).lower()}, {items}))')
open(d+'Taming.java','w').write('''package com.wildhaven;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

final class Taming {
    record Rule(int chance, boolean sneak, Item... foods) {
        boolean accepts(Item item) {
            return Arrays.asList(foods).contains(item);
        }

        String foodNames() {
            return Arrays.stream(foods).map(i -> i.getDescription().getString()).collect(Collectors.joining(" or "));
        }
    }

    static Rule of(String id) {
        return ALL.get(id);
    }

    private static final Map<String, Rule> ALL = Map.ofEntries(
'''+',\n'.join(rows)+');\n}\n')

W=d+'WildAnimal.java'; s=open(W).read()
# stay, follow and tempt goals apply to water animals too
a=s.index('            goalSelector.addGoal(2, new Goal() {'); b=s.index('            goalSelector.addGoal(3, new TemptGoal')
goals=s[a:b]; s=s[:a]+s[b:]
s=s.replace('    protected void registerGoals() {\n','    protected void registerGoals() {\n'+goals.replace('\n    ','\n').replace('            goalSelector','        goalSelector',1))
s=s.replace('new RandomSwimmingGoal(this, 1.0, 20));','new RandomSwimmingGoal(this, 1.0, 20));\n            goalSelector.addGoal(3, new TemptGoal(this, 1.2, this::isFood, false));')
a=s.index('    public boolean isFood('); b=s.index('    @Override',a)
s=s[:a]+'''    public boolean isFood(ItemStack stack) {
        return Taming.of(species().id()).accepts(stack.getItem());
    }

'''+s[b:]
s=s.replace('!species().aquatic() && !isBaby()','!isBaby()')
s=s.replace('''                if (!level().isClientSide) {
                    usePlayerItem''','''                if (!level().isClientSide) {
                    Taming.Rule rule = Taming.of(species().id());
                    if (rule.sneak() && !player.isShiftKeyDown()) {
                        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                                "Too shy! Crouch while feeding"), true);
                        return net.minecraft.world.InteractionResult.SUCCESS;
                    }
                    usePlayerItem''')
s=s.replace('random.nextInt(3) == 0','random.nextInt(rule.chance()) == 0')
s=s.replace('import net.minecraft.tags.ItemTags;\n','').replace('import net.minecraft.world.item.Items;\n','')
open(W,'w').write(s)

P=d+'GuideScreen.java'; s=open(P).read()
a=s.index('                "Food: "'); b=s.index('                "Breeding: "')
s=s[:a]+'''                "Favourite food: " + Taming.of(s.id()).foodNames(),
                "Taming: " + (Taming.of(s.id()).sneak() ? "Crouch and right-click" : "Right-click") + " an adult with its food. 1 in " + Taming.of(s.id()).chance() + " chance each try.",
                "Once tamed: Follows you. Right-click with an empty hand to make it stay or follow." + (s.aquatic() ? " It can only follow through water." : ""),
'''+s[b:]
s=s.replace('(s.aquatic() ? "Right-click two adults with food." : "Tame both adults, then feed both again.")','"Tame both adults, then feed both again."')
s=s.replace('"Swims around on its own."','"Swims around and follows its food."')
open(P,'w').write(s)
