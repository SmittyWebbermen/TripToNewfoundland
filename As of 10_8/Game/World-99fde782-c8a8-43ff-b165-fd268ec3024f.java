
public class World {

    public static Room buildWorld() {
        Room home = new Room("Home",
                "A small, worn-down shelter that barely keeps out the cold.");
        Room road = new Room("Road",
                "A cracked, overgrown road stretches out in both directions.");
        Room woods = new Room("Woods",
                "Tall trees surround you, their branches creaking in the wind.");
        Room cave = new Room("Cave",
                "A dark, damp cave. Water drips somewhere in the distance.");
        Room village = new Room("Abandoned Village",
                "Empty houses line a quiet street. Something feels off here.");
        Room newfoundland = new Room("Newfoundland",
                "A rocky, windswept coastline stretches out before you.");
        Room garden = new Room("Garden", "You really should take better care of this");
        Room farm = new Room("Farm","The crop looks poor this year");
        Room cellar = new Room("Cellar","Dark and cold. Dad said to never come down here at night...");
        
        
        home.addExit(road, 0);
        home.addExit(garden, 3);
        home.addExit(cellar, 5);
        cellar.addExit(home, 4);
        garden.addExit(woods, 0);
        garden.addExit(home,  2);
        road.addExit(home, 1);
        road.addExit(woods,  3);
        road.addExit(village, 0);
        village.addExit(road, 1);
        village.addExit(farm, 3);
        farm.addExit(village, 2);
        farm.addExit(woods, 1);
        woods.addExit(farm, 0);
        woods.addExit(garden, 1);
        woods.addExit(road, 2);
        woods.addExit(cave, 3);
        cave.addExit(woods, 2);
        cave.addExit(newfoundland, 4);
        newfoundland.addExit(cave, 5);
        
        
        

        // Items (one per room for now)
        home.setItem(new Item("map"));
        cellar.setItem(new Item("lantern"));
        woods.setItem(new Item("knife"));
        farm.setItem(new Item("bread"));

        return home;
    }

 /*     public static void main(String[] args) {
        Room currentRoom = buildWorld();
        System.out.println(currentRoom);  // Home
        
        currentRoom = currentRoom.getExit(0);
        System.out.println(currentRoom);  // Road
        
        currentRoom = currentRoom.getExit(0);
        System.out.println(currentRoom);  // Village
        
        currentRoom = currentRoom.getExit(3);
        System.out.println(currentRoom);  // Farm
        
        currentRoom = currentRoom.getExit(1);
        System.out.println(currentRoom);  // Woods
        
        currentRoom = currentRoom.getExit(3);
        System.out.println(currentRoom);  // Cave
        
        currentRoom = currentRoom.getExit(4);
        System.out.println(currentRoom);  // NewFoundLand
        
    }
*/      
      
      
      
}