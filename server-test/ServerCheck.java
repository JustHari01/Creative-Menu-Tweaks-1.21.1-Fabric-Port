package probe;
import com.goopswagger.creativemenutweaks.data.*;
import com.goopswagger.creativemenutweaks.network.*;
import net.minecraft.item.*;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
public class ServerCheck implements net.fabricmc.api.DedicatedServerModInitializer {
 public void onInitializeServer(){
  ServerLifecycleEvents.SERVER_STARTED.register(server->{
   var id=Identifier.of("probe","test");
   DataItemGroupManager.clear();
   var group=DataItemGroupManager.serverSnapshot().get(id);
   if(group==null)throw new AssertionError("missing datapack");
   var buf=new net.minecraft.network.RegistryByteBuf(io.netty.buffer.Unpooled.buffer(),server.getRegistryManager());
   var codec=AddDataItemGroupS2CPayload.CODEC;
   codec.encode(buf,new AddDataItemGroupS2CPayload(id,group));
   var decoded=codec.decode(buf);
   var items=new java.util.ArrayList<ItemStack>();
   items.add(Items.STONE.getDefaultStack());
   decoded.dataItemGroup().values.forEach(entry->entry.apply(items));
   if(buf.isReadable() || !id.equals(decoded.identifier()) || !decoded.dataItemGroup().icon.isOf(Items.APPLE) || !items.stream().map(ItemStack::getItem).toList().equals(java.util.List.of(Items.DIAMOND,Items.STONE,Items.GOLD_INGOT))) throw new AssertionError("sync/order");
   buf.release();
   System.out.println("PASS datapack, packet roundtrip, anchorless HEAD and AFTER placement");
  });
 }
}
