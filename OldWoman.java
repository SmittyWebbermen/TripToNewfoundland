/* Tyler C Smith */

// NPC you need to win: trades the crowbar for food. Remembers your pranks.
public class OldWoman extends NPC {
	private static final long serialVersionUID = 1L;
	private int convoNum;
	private boolean gaveCrowbar;
	private boolean scared;
	private boolean saidSign;

	public OldWoman() {
		super("woman");
	}

	private int pranks() {
		int count = 0;
		for (String flag : new String[] {"carved", "danced", "ghost"}) {
			if (Game.hasFlag(flag)) {
				count++;
			}
		}
		return count;
	}

	@Override
	public void talk() {
		if (scared) {
			say("Stay back, spirit! I gave you the crowbar, now leave me be!");
			return;
		}
		if (Game.hasFlag("carved") && !saidSign) {
			saidSign = true;
			say("Did you carve up our sign? Kids these days.");
		}
		switch(convoNum) {
		case 0:
			convoZero();
			break;
		case 1:   // asked for food
			say("Food first, crowbar second.");
			break;
		case 2:   // traded
			convoTwo();
			break;
		case 3:
			if (pranks() >= 2) {
				say("Get out of here, weirdo.");
			} else {
				say("Go on, before the bear finds you.");
			}
			break;
		}
	}

	public void convoZero() {
		say("Well, well. A traveler. Haven't seen one since the bear ate the mailman.");
		String[] responses = {
			"Did the bear really eat the mailman?",
			"What's with the TURN BACK sign?",
			"I need a way into my cellar."
		};
		int option = getResponse(responses);
		switch(option) {
		case 1:
			say("No. He moved to Florida. Same thing, really.");
			break;
		case 2:
			say("Keeps the tourists away. Didn't work on you, did it.");
			break;
		case 3:
			say("I've got a crowbar. But I'm starving. Bring me some food.");
			convoNum = 1;
			break;
		default:
			say("Speak up, dear. My ears went to Newfoundland years ago.");
		}
	}

	public void convoTwo() {
		say("Back again? What now?");
		String[] responses = {
			"How do I get past the bear?",
			"Anything I should know about the cave?"
		};
		int option = getResponse(responses);
		switch(option) {
		case 1:
			say("Fight it if you're brave. Feed it if you're smart.");
			convoNum = 3;
			break;
		case 2:
			say("Bandits. Filthy ones. But even they can't stand a bad smell.");
			convoNum = 3;
			break;
		default:
			say("Hmph. Young people.");
		}
	}

	@Override
	public void giveItem(Item item) {
		if (!item.getName().equals("tomatoes")) {
			super.giveItem(item);
		} else if (gaveCrowbar) {
			say("You already got my crowbar. Keep your tomatoes.");
		} else if (convoNum != 1) {
			say("Who said I wanted those? Ask first, dear.");
		} else {
			Game.removeInventoryItem(item);
			Game.addInventoryItem(new Crowbar());
			gaveCrowbar = true;
			convoNum = 2;
			if (pranks() == 0) {
				say("Fresh tomatoes! Bless you. Here, take the crowbar.");
			} else if (pranks() == 1) {
				say("...Tomatoes. Fine. Thank you, I suppose. Here's your crowbar.");
			} else {
				say("Here. Take the crowbar. Please, just take it and go.");
			}
			Game.print("The old woman hands you a rusty crowbar.");
		}
	}

	@Override
	public void scare() {
		scared = true;
		Game.addFlag("womanScared");
		if (!gaveCrowbar) {
			gaveCrowbar = true;
			Game.addInventoryItem(new Crowbar());
			Game.print("The old woman shrieks, throws her crowbar at the ghost and slams the door. You pick it up.");
		} else {
			Game.print("The old woman shrieks and slams the door.");
		}
	}

	@Override
	public void attacked(Item weapon) {
		Game.gameOver("You swing at the old woman. The villagers drag you out of town. Nobody will help you now.");
	}
}
