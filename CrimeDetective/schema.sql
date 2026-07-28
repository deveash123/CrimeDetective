-- ==========================================================================
-- Crime Detective - SQLite Database Schema
-- An Interactive Murder Mystery Investigation Game
-- ==========================================================================
-- Engine  : SQLite 3.x
-- File    : data/crime_detective.db
-- ==========================================================================
-- SETUP (Optional - tables are auto-created by Java):
--   sqlite3 data/crime_detective.db < schema.sql
-- ==========================================================================

PRAGMA foreign_keys = ON;

-- ==========================================================================
-- TABLE 1: players
-- ==========================================================================
CREATE TABLE IF NOT EXISTS players (
    player_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT NOT NULL,
    score       INTEGER DEFAULT 0,
    rank_title  TEXT DEFAULT 'Rookie Detective',
    stars       TEXT DEFAULT '',
    start_time  INTEGER DEFAULT 0,
    case_solved INTEGER DEFAULT 0,
    created_at  TEXT DEFAULT (datetime('now','localtime'))
);

-- ==========================================================================
-- TABLE 2: evidence
-- ==========================================================================
CREATE TABLE IF NOT EXISTS evidence (
    evidence_id     INTEGER PRIMARY KEY,
    name            TEXT NOT NULL,
    description     TEXT,
    location        TEXT,
    importance      INTEGER DEFAULT 5,
    collected       INTEGER DEFAULT 0,
    analyzed        INTEGER DEFAULT 0,
    analysis_result TEXT,
    notebook_clue   TEXT
);

-- ==========================================================================
-- TABLE 3: suspects
-- ==========================================================================
CREATE TABLE IF NOT EXISTS suspects (
    suspect_id   INTEGER PRIMARY KEY,
    name         TEXT NOT NULL,
    age          INTEGER,
    occupation   TEXT,
    relationship TEXT,
    motive       TEXT,
    alibi        TEXT,
    secret       TEXT,
    guilty       INTEGER DEFAULT 0,
    questioned   INTEGER DEFAULT 0
);

-- ==========================================================================
-- TABLE 4: visited_rooms
-- ==========================================================================
CREATE TABLE IF NOT EXISTS visited_rooms (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    player_id INTEGER NOT NULL,
    room_name TEXT NOT NULL,
    FOREIGN KEY (player_id) REFERENCES players(player_id) ON DELETE CASCADE
);

-- ==========================================================================
-- TABLE 5: notebook_notes
-- ==========================================================================
CREATE TABLE IF NOT EXISTS notebook_notes (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    player_id INTEGER NOT NULL,
    note_text TEXT NOT NULL,
    FOREIGN KEY (player_id) REFERENCES players(player_id) ON DELETE CASCADE
);

-- ==========================================================================
-- TABLE 6: questioned_suspects
-- ==========================================================================
CREATE TABLE IF NOT EXISTS questioned_suspects (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    player_id  INTEGER NOT NULL,
    suspect_id INTEGER NOT NULL,
    FOREIGN KEY (player_id) REFERENCES players(player_id) ON DELETE CASCADE
);

-- ==========================================================================
-- TABLE 7: leaderboard
-- ==========================================================================
CREATE TABLE IF NOT EXISTS leaderboard (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    player_name TEXT NOT NULL,
    score       INTEGER DEFAULT 0,
    rank_title  TEXT,
    stars       TEXT,
    record_date TEXT,
    created_at  TEXT DEFAULT (datetime('now','localtime'))
);

-- ==========================================================================
-- SEED DATA: Evidence Items (15 forensic evidence objects)
-- ==========================================================================
INSERT INTO evidence (evidence_id, name, description, location, importance, collected, analyzed, analysis_result, notebook_clue) VALUES
(1,  'Knife',         'A sharp hunting knife found stained with dark blood near the victim''s desk.', 'Office', 10, 0, 0,
     'Victim''s blood confirmed on the blade edge. Partial fingerprint matches John Carter on the hilt.',
     'The knife bears John Carter''s partial fingerprint and Richard''s blood.'),

(2,  'Blood Sample',  'A dark pool of dried blood on the hardwood floor near the victim''s chair.', 'Office', 9, 0, 0,
     'DNA analysis confirms blood belongs exclusively to Richard Mason. Blood loss was lethal.',
     'Blood near the desk confirms Richard Mason died of severe hemorrhaging in his Office.'),

(3,  'Broken Glass',  'Smashed glass shards from a crystal whiskey decanter scattered on the floor.', 'Living Room', 6, 0, 0,
     'Traces of a high-potency sedative (Zolpidem) found mixed with 20-year Scotch whiskey.',
     'The whiskey decanter in the Living Room was spiked with a heavy sedative.'),

(4,  'Footprints',    'Deep muddy boot impressions pressed into the damp flowerbed outside the garden patio.', 'Garden', 7, 0, 0,
     'Prints made by Size 10 heavy military-style work boots. Tread matches garden access path.',
     'Muddy size 10 boot prints in the Garden lead from the patio directly toward the Garage.'),

(5,  'Fingerprints',  'Smudged greasy prints recovered from the numeric keypad of the victim''s wall safe.', 'Office', 8, 0, 0,
     'Dactyloscopy confirms dual prints: Richard Mason and John Carter. Safe accessed at 10:40 PM.',
     'John Carter''s fingerprints are on the victim''s safe keypad, accessed 5 minutes before death.'),

(6,  'Letter',        'A crumpled handwritten letter discovered hidden underneath the mattress.', 'Bedroom', 8, 0, 0,
     'Handwriting matches John Carter. Letter reads: ''Transfer the $2 Million by midnight or the fraud audit goes public.''',
     'Blackmail letter from John Carter demanding $2M transfer under threat of public ruin.'),

(7,  'Wallet',        'A genuine leather wallet lying near the entrance hall coat rack.', 'Entrance', 5, 0, 0,
     'Contains Richard Mason''s driver license, $500 cash, but his corporate black credit card is missing.',
     'Richard''s wallet at Entrance contains cash, but his corporate credit card was taken.'),

(8,  'Phone',         'Victim''s smartphone with a severely cracked screen found lodged under a chair.', 'Office', 9, 0, 0,
     'Forensics recovered deleted message sent at 10:35 PM from ''J.C.'': ''I''m coming up now. You won''t ruin me.''',
     'Deleted text from John Carter at 10:35 PM proves he entered the office right before the murder.'),

(9,  'Security Card', 'An electronic access keycard dropped behind a heavy metal workbench.', 'Garage', 8, 0, 0,
     'Card ID #4092 assigned to John Carter. System log shows swipe at Security Room door at 10:41 PM.',
     'John Carter''s keycard #4092 was used to enter the Security Room at 10:41 PM.'),

(10, 'CCTV Footage',  'A digital recording drive extracted from the main surveillance server rack.', 'Security Room', 9, 0, 0,
     'Video feed cuts out abruptly at 10:42 PM due to manual keycard override. Resumes at 10:50 PM.',
     'CCTV feed was manually shut down between 10:42 PM and 10:50 PM covering the time of murder.'),

(11, 'Poison Bottle', 'An unlabeled amber glass vial containing chemical residue hidden behind wine bottles.', 'Basement', 7, 0, 0,
     'Lab tests identify liquid Cyanide and Concentrated Zolpidem. Matches sedative in decanter.',
     'Poison vial in Basement contains the same Zolpidem found in Richard''s whiskey.'),

(12, 'Key',           'A small brass master key submerged in the kitchen trash bin under leftover food.', 'Kitchen', 6, 0, 0,
     'Key opens Richard''s private desk drawer where altered financial audit reports were kept.',
     'Brass key in Kitchen unlocks desk drawer holding secret offshore audit files.'),

(13, 'Shoe Print',    'A faint dusty footprint on the dark velvet rug near the fireplace.', 'Living Room', 6, 0, 0,
     'Size 10 formal leather shoe with distinctive right heel wear matching John Carter''s footwear.',
     'Dusty shoe print in Living Room matches John Carter''s size 10 formal leather shoes.'),

(14, 'Watch',         'An expensive gold Patek Philippe wristwatch on the victim''s wrist with shattered glass.', 'Office', 9, 0, 0,
     'Watch mechanism jammed by direct force shock. Hands frozen precisely at 10:45 PM.',
     'The victim''s smashed watch proves the violent assault occurred exactly at 10:45 PM.'),

(15, 'Coffee Cup',    'A half-empty ceramic mug sitting on the kitchen counter next to the stove.', 'Kitchen', 5, 0, 0,
     'Contains Earl Grey tea residue mixed with dissolved sleeping powder. Prepared by Assistant David.',
     'Tea in Kitchen contains sleeping powder. David admitted preparing tea to put Richard to sleep.');

-- ==========================================================================
-- SEED DATA: Suspects (4 suspects, John Carter is the murderer)
-- ==========================================================================
INSERT INTO suspects (suspect_id, name, age, occupation, relationship, motive, alibi, secret, guilty, questioned) VALUES
(1, 'Emily Mason', 45, 'Philanthropist / Heiress', 'Victim''s Wife',
    'Stands to inherit Richard''s $20 Million estate and mansion.',
    'Claims she was in the Bedroom reading a book from 10:15 PM.',
    'Was secretly transferring joint accounts to offshore holdings.',
    0, 0),

(2, 'John Carter', 54, 'Co-Founder & CFO', 'Business Partner',
    'Richard discovered John embezzled $5M and threatened audit exposure tonight.',
    'Claims he left Mason Mansion at 10:00 PM and went straight home.',
    'Disabled security cameras at 10:42 PM and stabbed Richard at 10:45 PM.',
    1, 0),

(3, 'David Brown', 29, 'Executive Assistant', 'Personal Assistant',
    'Angry over denied Vice President promotion and unpaid bonuses.',
    'Claims he was in the Kitchen washing tea cups between 10:30 PM and 11:00 PM.',
    'Doped Richard''s tea with sleeping pills to steal desk key and copy files.',
    0, 0),

(4, 'Alex Smith', 32, 'Head of Security', 'Security Guard',
    'Heavy gambling debts owed to dangerous loan sharks.',
    'Claims he was guarding gate and monitoring Security Room screens.',
    'Took a $10,000 cash bribe from John Carter to ignore camera outage.',
    0, 0);

-- ==========================================================================
-- Indexes for performance
-- ==========================================================================
CREATE INDEX IF NOT EXISTS idx_visited_rooms_player ON visited_rooms(player_id);
CREATE INDEX IF NOT EXISTS idx_notebook_notes_player ON notebook_notes(player_id);
CREATE INDEX IF NOT EXISTS idx_questioned_player ON questioned_suspects(player_id);
CREATE INDEX IF NOT EXISTS idx_leaderboard_score ON leaderboard(score DESC);
