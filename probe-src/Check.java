package probe;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
public class Check implements PreLaunchEntrypoint {
 public void onPreLaunch(){
  try{
   for(String n:new String[]{"client.gui.screen.ingame.CreativeInventoryScreen","item.ItemGroup","item.ItemGroups","loot.LootTable","loot.entry.CombinedEntry","loot.entry.LeafEntry"})
    Class.forName("net.minecraft."+n,false,getClass().getClassLoader()).getDeclaredMethods();
   System.out.println("PASS client mixin transformation");
   Runtime.getRuntime().halt(0);
  }catch(Throwable e){e.printStackTrace();Runtime.getRuntime().halt(1);}
 }
}
