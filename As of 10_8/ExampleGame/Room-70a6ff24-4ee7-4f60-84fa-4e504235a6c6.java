

public class Room {
	private String name;
	private String description;
	private Room[] exits;
	private Item item;   // each room holds at most one item (for now)

	public Room(String name, String description) {
		this.name = name;
		this.description = description;
		this.exits = new Room[6];
		this.item = null;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String toString() {
		return name + "\n" + description;
	}

	public void addExit(Room room, int direction) {
		exits[direction] = room;
	}

	public Room getExit(int direction) {
		return exits[direction];
	}

	public Item getItem() {
		return item;
	}

	public void setItem(Item item) {
		this.item = item;
	}

	public Item removeItem() {
		Item taken = item;
		item = null;
		return taken;
	}
}
