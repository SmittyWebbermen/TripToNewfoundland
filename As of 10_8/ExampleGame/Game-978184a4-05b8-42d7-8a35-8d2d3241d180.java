/* Tyler C Smith */

import java.util.ArrayList;
import java.util.Scanner;

public class Game {

	private static Room currentRoom = World.buildWorld();
	private static ArrayList<Item> inventory = new ArrayList<Item>();

	public static void main(String[] args) {
		runGame();
	}

	private static void move(String direction) {
		Room next;
		switch (direction) {
		case "east": next = currentRoom.getExit(0);
			break;
		case "west": next = currentRoom.getExit(1);
			break;
		case "north": next = currentRoom.getExit(2);
			break;
		case "south": next = currentRoom.getExit(3);
			break;
		case "up": next = currentRoom.getExit(4);
			break;
		case "down": next = currentRoom.getExit(5);
			break;
		default:
			Game.print("Not a valid direction of travel.");
			return;
		}
		if (next == null) {
			Game.print("You can't go that way.");
		} else {
			currentRoom = next;
		}
	}

	private static void takeItem(String name) {
		Item item = currentRoom.getItem();
		if (item == null || !item.toString().equals(name)) {
			Game.print("There is no " + name + " to take.");
		} else {
			currentRoom.removeItem();
			inventory.add(item);
			Game.print("You take the " + item + " and carry it with you!");
		}
	}

	private static void showInventory() {
		if (inventory.isEmpty()) {
			Game.print("You are carrying nothing.");
		} else {
			Game.print("You are carrying:");
			for (Item item : inventory) {
				Game.print(item);
			}
		}
	}

	public static void runGame() {
		Scanner input = new Scanner(System.in);
		String command = "";

		while (!command.equals("exit")) {
			Game.print(currentRoom);

			Game.print("Enter a command(Enter exit to stop): ");
			String choice = input.nextLine().toLowerCase();
			
			choice = choice.replaceAll("\\b(the|to)\\b", "");
			choice = choice.replaceAll("\\s+", " ").trim();
			
			String[] words = choice.split(" ");
			command = words[0];

			switch (command) {
			case "east":
			case "west":
			case "north":
			case "south":
			case "up":
			case "down":
				move(command);
				break;
			case "go":
				if(words.length < 2) {
					Game.print("Go where?");
				}else {
					move(words[1]);
				}
				break;
			case "take":
				if (words.length < 2) {
					Game.print("Take what?");
				}else {
					takeItem(words[1]);
				}
				break;
			case "i":
				showInventory();
				break;
			case "exit":
				Game.print("Yeah, alright. I was bored playing with you too.");
				break;
			default:
				Game.print("Not a valid command.");
				break;
			}
		}
		input.close();
	}

	public static void print(Object obj) {
		System.out.println(obj);
	}
}


//	Game Name:  A Trip to Newfoundland
//	Map:		Home. The Woods. The Creek. The Cave. Newfoundland. Abandoned Town.
//	Goal:		To make it to Newfoundland alive
//	Obstacles:	pirate/bandits. Bear/Ogre. Traps. locals.