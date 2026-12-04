
# Foreword
Hello, Deeper here. Recently, I went on an adventure in White Glacier to help Uncle Frod with his research. AND DUDE YOU WOULDN'T BELIEVE IT, the anomaly compressed my entire adventure into a game! Thus, in this README, I'll explain how to use this program so you can relive my wacky adventure (if you're interested that is).

# Device Requirements
Basically, any PC with Java 17 or above should work. Oh you need keyboard for control too.

# How to Run
**Easy Way**
1. Download or clone this repository.
2. Open the downloaded repository folder.
3. Click on `NangorFalls.jar`.
4. Choose the UI style you like. CLI if you want the ASCII style, or GUI if you want the pixel art style.

Pretty simple, right? Even Mebel will have an easy time using it.
But if you want to do it the hard way, follow the steps below.

**Hard Way**
1. Open your terminal and make sure the selected directory is the one where you stored the game.
2. Type the following command:

   ```bash
   gradle run
   ```

3. Wait for the game to compile and launch.

# How to Play
Hiyaaa, Mebel here :D! I'm taking over this README muehehehe (because Deeper sucks at explaining things)

**What to do**
Defeat all enemies and reach the exit before the timer runs out.

**Control**
- Arrow keys = navigate the main menu
- Enter = select
- Esc = return or pause
- WASD = move around the map
- 1 = change bomb type to Normal Bomb
- 2 = change bomb type to Pumped Bomb
- 3 = change bomb type to Remote Bomb
- Space = place bomb
- Q = detonate Remote Bomb
- F = kick bomb

Well, that's all! Have a fun journey~

# Features
| Feature | Description | Status |
|---|---|---|
| F00 - Game Initialization | Initializes the map, player, enemies, bombs, score, timer, and game state before starting the game. | Completed |
| F01 - Player | Allows Deeper to move around the map, place bombs, collect power-ups, lose lives, and respawn. | Completed |
| F02 - Bomb | Includes Normal Bomb, Pumped Bomb, and Remote Bomb, each with its own explosion behavior and properties. | Completed |
| F03 - Explosion | Handles bomb explosions, blast range, chain reactions, damage, and interactions with map objects. | Completed |
| F04 - Block | Implements Indestructible Blocks, Destructible Blocks, and Reinforced Blocks with different destruction rules. | Completed |
| F05 - Enemy | Implements Patrol and Chase enemies, along with the White Glacier boss, Mantis, and its attack patterns. | Completed |
| F06 - Power-Up | Includes Bomb Up, Fire Up, Speed Up, Remote Detonator, and Heart power-ups. | Completed |
| F07 - Map | Implements the White Glacier map, including Ice Tiles and their slippery movement mechanics. | Completed |
| F08 - Score | Tracks score gained from defeating enemies and calculates bonus score from remaining lives and time. | Completed |
| F09 - Game Flow | Handles the main menu, gameplay states, pause, restart, victory, defeat, and game-over flow. | Completed |
| B01 - GUI | Adds a graphical interface with pixel art, animated sprites, and visual gameplay elements. | The GUI still needs to be improved. I should tweak this if I have free time. |
| B02 - Bomb Kick | Allows the player to kick bombs and move them along the map until they hit an obstacle or another blocking object. | Completed |
| BXX - Creativity: BGM & Sound Effects | Adds background music and sound effects to make the game feel more alive and immersive. | Completed |

# Tribute
| Member | Task |
|---|---|
| Erin | [Assigned features and responsibilities] |
| Izar | [Assigned features and responsibilities] |
| Suci | [Assigned features and responsibilities] |
| Virdhi | [Assigned features and responsibilities] |

# Tribute
Suprisingly i got some help from a mysterious traveler with my adventure.

| Member | Task |
|---|---|
| Erin Cherryl Angela | 1. Divided the tasks among team members.<br>2. Designed the code architecture.<br>3. Implemented game initialization, player, map, game flow, bomb kick, sfx, bgm, CLI display, and GUI display. |
| Virdhi Yastana Buma | 1. Implemented the Enemy feature (F05). |
| Eka Suci Ramadhani | 1. Implemented the Bomb (F02) and Explosion (F03) features.<br>2. Created the class diagram for F02 and F03. |
| Muhammad Nabil Aizar Ramadhan | 1. Implemented the Block (F04) and Power-Up (F06) features.<br>2. Implemented the initial version of the Score feature (F08). |

| Assets | Credit |
|---|---|
| Bomb Sprite | Filia |
| Explosion Animation | Filia |
| Other 2D Sprites | Pokémon |
| Bomb Sound Effects | Aza |
| Main Menu BGM | Gravity Falls |
| Map BGM | Pokémon |
| Boss BGM | Arknights |
| Win BGM | Fate/Grand Order |
| Other assets | Various Open-Source Contributors |

# Afterword
Thank you for reading, and I hope you enjoy the game. I hope to see you again on the next adventure!
Deeper signing out.
Mebel signing out too!

p.s. other documentation can be accessed in the documentation folder