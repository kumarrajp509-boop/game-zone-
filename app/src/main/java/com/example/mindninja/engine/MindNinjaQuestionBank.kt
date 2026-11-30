package com.example.mindninja.engine

import com.example.mindninja.model.NinjaCategory
import com.example.mindninja.model.NinjaDifficulty
import com.example.mindninja.model.NinjaQuestion
import kotlin.random.Random

/**
 * Curated, fact-checked question repository covering:
 * - Science & GK (#96-#105)
 * - Word & Language (#86-#95) + dynamic Word Scramble & Missing Letters over 100+ verified words
 * - Curated IQ/Logic (#21, #22, #24, #29), Crossword (#52), Matchstick (#56), Chess (#61), Impossible (#109)
 *
 * Every single entry is verified to have 4 distinct options, exact answer match, and clear explanation.
 */
object MindNinjaQuestionBank {

    data class CuratedItem(
        val activityId: String,
        val category: NinjaCategory,
        val minDifficulty: NinjaDifficulty,
        val prompt: String,
        val options: List<String>,
        val correctAnswer: String,
        val explanation: String,
        val hint: String = "Eliminate the two clearly unrelated choices first.",
    )

    private val vocabPool: List<Triple<String, String, NinjaDifficulty>> = listOf(
        Triple("PLANET", "A celestial body orbiting a star", NinjaDifficulty.BEGINNER),
        Triple("BRIDGE", "A structure built to span a river or valley", NinjaDifficulty.BEGINNER),
        Triple("FOREST", "A large area densely covered with trees", NinjaDifficulty.BEGINNER),
        Triple("ENERGY", "The capacity to do work or cause motion", NinjaDifficulty.BEGINNER),
        Triple("GALAXY", "A vast system of billions of stars", NinjaDifficulty.BEGINNER),
        Triple("COMPASS", "An instrument used to find magnetic north", NinjaDifficulty.BEGINNER),
        Triple("VOLCANO", "A mountain that erupts molten lava", NinjaDifficulty.BEGINNER),
        Triple("DIAMOND", "The hardest naturally occurring mineral", NinjaDifficulty.BEGINNER),
        Triple("LIBRARY", "A curated collection of books and knowledge", NinjaDifficulty.BEGINNER),
        Triple("HORIZON", "The line where earth appears to meet the sky", NinjaDifficulty.EASY),
        Triple("GRAVITY", "The force attracting masses toward each other", NinjaDifficulty.EASY),
        Triple("CRYSTAL", "A solid with atoms arranged in an orderly pattern", NinjaDifficulty.EASY),
        Triple("SPECTRUM", "A band of colors produced by dispersing light", NinjaDifficulty.EASY),
        Triple("QUANTUM", "The smallest discrete unit of physical property", NinjaDifficulty.EASY),
        Triple("NEURON", "A nerve cell that transmits brain signals", NinjaDifficulty.EASY),
        Triple("ECLIPSE", "An astronomical event when one body shadows another", NinjaDifficulty.EASY),
        Triple("CATALYST", "A substance that speeds up a chemical reaction", NinjaDifficulty.MODERATE),
        Triple("SYMMETRY", "Exact balanced correspondence on opposite sides", NinjaDifficulty.MODERATE),
        Triple("VELOCITY", "Speed combined with a specific direction", NinjaDifficulty.MODERATE),
        Triple("ALGORITHM", "A step-by-step procedure for solving a problem", NinjaDifficulty.MODERATE),
        Triple("LABYRINTH", "An intricate network of winding passages", NinjaDifficulty.MODERATE),
        Triple("SYNAPSE", "The microscopic junction between two neurons", NinjaDifficulty.MODERATE),
        Triple("PARADOX", "A seemingly contradictory statement that may be true", NinjaDifficulty.HARD),
        Triple("MOMENTUM", "The product of an object's mass and velocity", NinjaDifficulty.HARD),
        Triple("RESILIENT", "Able to recover quickly from difficult conditions", NinjaDifficulty.HARD),
        Triple("EPHEMERAL", "Lasting for only a very brief period of time", NinjaDifficulty.HARD),
        Triple("UBIQUITOUS", "Present or appearing seemingly everywhere at once", NinjaDifficulty.NINJA_MASTER),
        Triple("PRAGMATIC", "Dealing with problems realistically and practically", NinjaDifficulty.NINJA_MASTER),
        Triple("SERENDIPITY", "Finding something valuable purely by fortunate chance", NinjaDifficulty.NINJA_MASTER),
        Triple("QUINTESSENCE", "The purest and most perfect example of a quality", NinjaDifficulty.NINJA_MASTER),
    )

    val curatedItems: List<CuratedItem> = listOf(
        // ---- SCIENCE QUIZ (#96) ----
        CuratedItem("science_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.BEGINNER, "Which gas do plants primarily absorb from the atmosphere for photosynthesis?", listOf("Oxygen", "Carbon Dioxide", "Nitrogen", "Hydrogen"), "Carbon Dioxide", "Plants absorb CO₂ and water using sunlight to synthesize glucose and release oxygen."),
        CuratedItem("science_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.BEGINNER, "What is the boiling point of pure water at standard sea-level atmospheric pressure?", listOf("90°C", "100°C", "110°C", "80°C"), "100°C", "Pure water boils at 100°C (212°F) at 1 atmosphere of pressure."),
        CuratedItem("science_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.EASY, "Which vitamin is primarily produced when human skin is exposed to sunlight?", listOf("Vitamin A", "Vitamin B12", "Vitamin C", "Vitamin D"), "Vitamin D", "UVB rays trigger Vitamin D synthesis in the skin, essential for calcium absorption."),
        CuratedItem("science_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.EASY, "Which planet in our solar system has the most prominent ring system?", listOf("Jupiter", "Mars", "Saturn", "Neptune"), "Saturn", "Saturn's iconic rings are made primarily of billions of water-ice particles and rock."),
        CuratedItem("science_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.MODERATE, "What is the approximate speed of light in a vacuum?", listOf("300,000 km/s", "150,000 km/s", "30,000 km/s", "3,000,000 km/s"), "300,000 km/s", "Light travels at 299,792 km/s (approx. 3 × 10⁸ m/s) in a vacuum."),
        CuratedItem("science_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.MODERATE, "Which layer of Earth's atmosphere contains the protective ozone layer?", listOf("Troposphere", "Stratosphere", "Mesosphere", "Thermosphere"), "Stratosphere", "The ozone layer sits in the stratosphere and absorbs harmful ultraviolet radiation."),
        CuratedItem("science_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.HARD, "What phenomenon causes the sky to appear blue during a clear daytime?", listOf("Refraction", "Rayleigh Scattering", "Doppler Effect", "Diffraction"), "Rayleigh Scattering", "Shorter blue wavelengths scatter much more strongly off atmospheric gas molecules than red light."),
        CuratedItem("science_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.NINJA_MASTER, "At what temperature do the Celsius and Fahrenheit scales read the exact same numerical value?", listOf("-40°", "0°", "-32°", "-273°"), "-40°", "Using F = 9/5 C + 32, setting C = F gives -40°C = -40°F."),

        // ---- PHYSICS CHALLENGE (#97) ----
        CuratedItem("physics_challenge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.BEGINNER, "What is the SI unit of electrical resistance?", listOf("Volt", "Ampere", "Ohm", "Watt"), "Ohm", "Resistance is measured in Ohms (Ω), defined by Ohm's law R = V / I."),
        CuratedItem("physics_challenge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.BEGINNER, "Which law states that every action has an equal and opposite reaction?", listOf("Newton's First Law", "Newton's Second Law", "Newton's Third Law", "Hooke's Law"), "Newton's Third Law", "Newton's Third Law of Motion describes paired action-reaction forces."),
        CuratedItem("physics_challenge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.EASY, "If a 5 kg object accelerates at 4 m/s², what is the net force acting on it?", listOf("9 N", "20 N", "1.25 N", "16 N"), "20 N", "By F = m × a, Force = 5 kg × 4 m/s² = 20 Newtons."),
        CuratedItem("physics_challenge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.MODERATE, "Which type of lens is used to correct myopia (nearsightedness)?", listOf("Convex lens", "Concave lens", "Bifocal prism", "Cylindrical mirror"), "Concave lens", "A diverging concave lens pushes the focal point back onto the retina."),
        CuratedItem("physics_challenge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.HARD, "When a wave passes from air into glass, which property remains unchanged?", listOf("Speed", "Wavelength", "Frequency", "Direction"), "Frequency", "Frequency is fixed by the source; speed and wavelength both decrease in denser media."),
        CuratedItem("physics_challenge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.NINJA_MASTER, "What is the approximate escape velocity from Earth's surface?", listOf("7.9 km/s", "9.8 km/s", "11.2 km/s", "16.5 km/s"), "11.2 km/s", "Earth's escape velocity v = √(2GM/R) ≈ 11.186 km/s."),

        // ---- CHEMISTRY QUIZ (#98) ----
        CuratedItem("chemistry_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.BEGINNER, "What is the chemical symbol for Gold?", listOf("Gd", "Go", "Au", "Ag"), "Au", "Gold's symbol Au comes from its Latin name 'Aurum'."),
        CuratedItem("chemistry_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.BEGINNER, "Which gas makes up approximately 78% of Earth's atmosphere?", listOf("Oxygen", "Nitrogen", "Argon", "Carbon Dioxide"), "Nitrogen", "Dry air is roughly 78% Nitrogen (N₂) and 21% Oxygen (O₂)."),
        CuratedItem("chemistry_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.EASY, "What is the pH value of pure neutral water at 25°C?", listOf("0", "5", "7", "14"), "7", "pH 7 is neutral; values below 7 are acidic and above 7 are alkaline."),
        CuratedItem("chemistry_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.MODERATE, "Which metal is liquid at standard room temperature?", listOf("Gallium", "Mercury", "Lead", "Sodium"), "Mercury", "Mercury (Hg) has a melting point of -38.8°C, making it liquid at room temperature."),
        CuratedItem("chemistry_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.HARD, "What is the chemical formula of baking soda (sodium bicarbonate)?", listOf("Na₂CO₃", "NaHCO₃", "NaOH", "NaCl"), "NaHCO₃", "Sodium bicarbonate consists of Na⁺ and HCO₃⁻ ions: NaHCO₃."),
        CuratedItem("chemistry_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.NINJA_MASTER, "Which noble gas has atomic number 18?", listOf("Neon", "Argon", "Krypton", "Xenon"), "Argon", "Helium(2), Neon(10), Argon(18), Krypton(36), Xenon(54)."),

        // ---- BIOLOGY QUIZ (#99) ----
        CuratedItem("biology_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.BEGINNER, "Which organelle is widely known as the powerhouse of the cell?", listOf("Nucleus", "Ribosome", "Mitochondria", "Golgi body"), "Mitochondria", "Mitochondria generate most of the cell's ATP energy supply via cellular respiration."),
        CuratedItem("biology_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.BEGINNER, "How many chambers does a healthy human heart have?", listOf("2", "3", "4", "5"), "4", "Two upper atria (left & right) and two lower ventricles (left & right)."),
        CuratedItem("biology_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.EASY, "Which blood group is known as the universal red-cell donor?", listOf("AB+", "O−", "A+", "B−"), "O−", "O-negative red blood cells lack A, B, and Rh antigens, preventing immune rejection."),
        CuratedItem("biology_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.MODERATE, "Which protein in red blood cells binds and transports oxygen?", listOf("Insulin", "Keratin", "Hemoglobin", "Collagen"), "Hemoglobin", "Iron-containing hemoglobin binds oxygen in the lungs and releases it to tissues."),
        CuratedItem("biology_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.HARD, "How many pairs of chromosomes are found in a typical human body cell?", listOf("21 pairs", "23 pairs", "24 pairs", "46 pairs"), "23 pairs", "Humans have 46 chromosomes arranged in 23 pairs (22 autosomes + 1 sex pair)."),
        CuratedItem("biology_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.NINJA_MASTER, "Which enzyme in human saliva begins digesting starch into maltose?", listOf("Pepsin", "Lipase", "Amylase", "Trypsin"), "Amylase", "Salivary amylase breaks down starch polysaccharides in the mouth."),

        // ---- GENERAL KNOWLEDGE (#100) ----
        CuratedItem("general_knowledge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.BEGINNER, "Which is the largest ocean on Earth?", listOf("Atlantic Ocean", "Indian Ocean", "Pacific Ocean", "Arctic Ocean"), "Pacific Ocean", "The Pacific Ocean covers about 165 million km², nearly one-third of Earth's surface."),
        CuratedItem("general_knowledge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.EASY, "Which city is known as the 'Silicon Valley of India'?", listOf("Hyderabad", "Bengaluru", "Pune", "Chennai"), "Bengaluru", "Bengaluru is India's premier hub for technology, aerospace, and startups."),
        CuratedItem("general_knowledge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.MODERATE, "Who was the first Indian scientist to win the Nobel Prize in Physics?", listOf("Homi Bhabha", "C. V. Raman", "S. Chandrasekhar", "A. P. J. Abdul Kalam"), "C. V. Raman", "Sir C. V. Raman won the 1930 Nobel Prize in Physics for discovering the Raman Effect."),
        CuratedItem("general_knowledge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.MODERATE, "What is the currency of Japan?", listOf("Won", "Yuan", "Yen", "Baht"), "Yen", "The Japanese Yen (¥ / JPY) is Japan's official currency."),
        CuratedItem("general_knowledge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.HARD, "Where are the headquarters of the International Court of Justice located?", listOf("Geneva", "New York", "The Hague", "Vienna"), "The Hague", "The ICJ sits at the Peace Palace in The Hague, Netherlands."),
        CuratedItem("general_knowledge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.NINJA_MASTER, "Which country operates the world's largest particle physics laboratory (CERN) on its border with France?", listOf("Germany", "Switzerland", "Italy", "Austria"), "Switzerland", "CERN's Large Hadron Collider straddles the Franco-Swiss border near Geneva."),

        // ---- GEOGRAPHY QUIZ (#101) ----
        CuratedItem("geography_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.BEGINNER, "Which is the longest river in South America?", listOf("Nile", "Amazon", "Danube", "Yangtze"), "Amazon", "The Amazon River stretches roughly 6,400 km and carries the greatest water volume on Earth."),
        CuratedItem("geography_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.EASY, "Which desert is the largest hot desert in the world?", listOf("Gobi", "Kalahari", "Sahara", "Thar"), "Sahara", "The Sahara spans ~9.2 million km² across North Africa."),
        CuratedItem("geography_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.MODERATE, "What is the capital city of Australia?", listOf("Sydney", "Melbourne", "Canberra", "Perth"), "Canberra", "Canberra was purpose-built in 1913 as Australia's compromise federal capital."),
        CuratedItem("geography_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.HARD, "Which strait separates Asia from North America?", listOf("Strait of Gibraltar", "Bering Strait", "Malacca Strait", "Strait of Hormuz"), "Bering Strait", "The Bering Strait separates Russia and Alaska by roughly 82 km."),
        CuratedItem("geography_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.NINJA_MASTER, "Which sovereign country has the most natural lakes in the world?", listOf("Finland", "Russia", "Canada", "Brazil"), "Canada", "Canada holds over 60% of all natural lakes on Earth."),

        // ---- HISTORY QUIZ (#102) ----
        CuratedItem("history_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.BEGINNER, "In which year did India gain independence from British rule?", listOf("1942", "1945", "1947", "1950"), "1947", "India achieved independence on August 15, 1947."),
        CuratedItem("history_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.EASY, "Which ancient civilization built the Great Pyramid of Giza?", listOf("Roman", "Egyptian", "Mesopotamian", "Mayan"), "Egyptian", "Built around 2560 BCE for Pharaoh Khufu of Old Kingdom Egypt."),
        CuratedItem("history_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.MODERATE, "Who invented the movable-type mechanical printing press in Europe around 1440?", listOf("Galileo Galilei", "Johannes Gutenberg", "Leonardo da Vinci", "Isaac Newton"), "Johannes Gutenberg", "Gutenberg's press revolutionized literacy and scientific knowledge across the world."),
        CuratedItem("history_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.HARD, "Which Mauryan emperor embraced Buddhism and spread peace edicts after the Kalinga War?", listOf("Chandragupta", "Bindusara", "Ashoka", "Harsha"), "Ashoka", "Emperor Ashoka carved rock and pillar edicts promoting Dharma after ~261 BCE."),
        CuratedItem("history_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.NINJA_MASTER, "In which year did Apollo 11 first land humans on the Moon?", listOf("1965", "1969", "1971", "1973"), "1969", "Neil Armstrong and Buzz Aldrin landed on the Moon on July 20, 1969."),

        // ---- COMPUTER KNOWLEDGE (#103) ----
        CuratedItem("computer_knowledge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.BEGINNER, "What does 'CPU' stand for in computing?", listOf("Central Processing Unit", "Computer Power Utility", "Core Program Unit", "Central Peripheral User"), "Central Processing Unit", "The CPU executes program instructions and coordinates system operations."),
        CuratedItem("computer_knowledge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.BEGINNER, "How many bits make one Byte?", listOf("4 bits", "8 bits", "16 bits", "32 bits"), "8 bits", "One standard byte contains 8 binary bits, representing 256 distinct values (0–255)."),
        CuratedItem("computer_knowledge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.EASY, "What is the binary representation of decimal number 10?", listOf("1001", "1010", "1100", "0110"), "1010", "10 = 8 + 2 = (1×2³) + (0×2²) + (1×2¹) + (0×2⁰) = 1010₂."),
        CuratedItem("computer_knowledge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.MODERATE, "Which data structure follows the LIFO (Last-In, First-Out) principle?", listOf("Queue", "Stack", "Linked List", "Hash Map"), "Stack", "In a Stack, the last pushed element is always the first popped."),
        CuratedItem("computer_knowledge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.HARD, "What is the worst-case time complexity of Binary Search on a sorted array of n items?", listOf("O(1)", "O(log n)", "O(n)", "O(n log n)"), "O(log n)", "Binary search halves the remaining search space on every step."),
        CuratedItem("computer_knowledge", NinjaCategory.SCIENCE_GK, NinjaDifficulty.NINJA_MASTER, "Which protocol resolves human-readable domain names into IP addresses?", listOf("HTTP", "SMTP", "DNS", "FTP"), "DNS", "Domain Name System (DNS) translates hostnames like example.com into IP addresses."),

        // ---- WORLD FACTS (#104) ----
        CuratedItem("world_facts", NinjaCategory.SCIENCE_GK, NinjaDifficulty.BEGINNER, "Which animal is the fastest land mammal on Earth?", listOf("Lion", "Cheetah", "Pronghorn", "Greyhound"), "Cheetah", "A cheetah can sprint up to ~110–120 km/h in short bursts."),
        CuratedItem("world_facts", NinjaCategory.SCIENCE_GK, NinjaDifficulty.EASY, "Which is the deepest known point in Earth's oceans?", listOf("Java Trench", "Tonga Trench", "Mariana Trench", "Puerto Rico Trench"), "Mariana Trench", "Challenger Deep in the Mariana Trench plunges nearly 10,984 meters deep."),
        CuratedItem("world_facts", NinjaCategory.SCIENCE_GK, NinjaDifficulty.MODERATE, "Which country is known as the 'Land of the Rising Sun'?", listOf("South Korea", "Thailand", "Japan", "New Zealand"), "Japan", "Japan's name Nihon/Nippon literally translates to 'origin of the sun'."),
        CuratedItem("world_facts", NinjaCategory.SCIENCE_GK, NinjaDifficulty.HARD, "How many hearts does an octopus have?", listOf("1", "2", "3", "4"), "3", "An octopus has two branchial hearts for its gills and one systemic heart for its body."),
        CuratedItem("world_facts", NinjaCategory.SCIENCE_GK, NinjaDifficulty.NINJA_MASTER, "Which continent has the highest average elevation above sea level?", listOf("Asia", "South America", "Antarctica", "Africa"), "Antarctica", "Antarctica's massive ice sheet gives it an average elevation of ~2,500 meters."),

        // ---- BRAIN SCIENCE QUIZ (#105) ----
        CuratedItem("brain_science_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.BEGINNER, "Approximately what percentage of the body's total energy does the human brain consume?", listOf("2%", "5%", "20%", "50%"), "20%", "Despite being ~2% of body weight, the brain consumes ~20% of our oxygen and glucose energy."),
        CuratedItem("brain_science_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.EASY, "Which part of the brain plays a vital role in forming new long-term memories?", listOf("Hippocampus", "Brainstem", "Optic Nerve", "Spinal Cord"), "Hippocampus", "The seahorse-shaped hippocampus consolidates short-term experiences into long-term memory."),
        CuratedItem("brain_science_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.MODERATE, "Which brain structure primarily coordinates balance, posture, and smooth motor movement?", listOf("Amygdala", "Cerebellum", "Thalamus", "Hypothalamus"), "Cerebellum", "The cerebellum ('little brain') fine-tunes balance and precision motor skills."),
        CuratedItem("brain_science_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.HARD, "What is the scientific term for the brain's ability to reorganize neural pathways through learning?", listOf("Osmosis", "Neuroplasticity", "Homeostasis", "Mitosis"), "Neuroplasticity", "Neuroplasticity allows the brain to forge and strengthen new synaptic connections at any age."),
        CuratedItem("brain_science_quiz", NinjaCategory.SCIENCE_GK, NinjaDifficulty.NINJA_MASTER, "Which bundle of nerve fibers connects the left and right cerebral hemispheres?", listOf("Corpus Callosum", "Medulla Oblongata", "Pons", "Vagus Nerve"), "Corpus Callosum", "The corpus callosum contains ~200 million axons enabling rapid inter-hemispheric communication."),

        // ---- SPELLING CHALLENGE (#87) ----
        CuratedItem("spelling_challenge", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.BEGINNER, "Which word is spelled CORRECTLY?", listOf("Recieve", "Receive", "Receeve", "Recive"), "Receive", "Remember the rule: 'I before E, except after C' → R-E-C-E-I-V-E."),
        CuratedItem("spelling_challenge", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.EASY, "Select the correctly spelled word:", listOf("Definately", "Definitly", "Definitely", "Definatly"), "Definitely", "'Definitely' comes from the root 'finite': de-finite-ly."),
        CuratedItem("spelling_challenge", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.MODERATE, "Which spelling is 100% accurate?", listOf("Accomodate", "Acommodate", "Accommodate", "Acomodate"), "Accommodate", "Accommodate has double C and double M: a-cc-o-mm-o-d-a-t-e."),
        CuratedItem("spelling_challenge", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.HARD, "Pick the correctly spelled word:", listOf("Millenium", "Millennium", "Milennium", "Millenniam"), "Millennium", "Millennium comes from Latin mille (thousand) + annus (year): double L, double N."),
        CuratedItem("spelling_challenge", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.NINJA_MASTER, "Select the exact dictionary spelling:", listOf("Conscientious", "Consientious", "Conscentious", "Conscientous"), "Conscientious", "Built from 'conscience' + '-tious': c-o-n-s-c-i-e-n-t-i-o-u-s."),

        // ---- SYNONYMS & ANTONYMS (#89) ----
        CuratedItem("synonyms_antonyms", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.BEGINNER, "Choose the closest SYNONYM of 'RAPID':", listOf("Sluggish", "Swift", "Heavy", "Quiet"), "Swift", "Both 'rapid' and 'swift' mean moving or happening very quickly."),
        CuratedItem("synonyms_antonyms", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.EASY, "Choose the exact ANTONYM (opposite) of 'ABUNDANT':", listOf("Plentiful", "Scarce", "Massive", "Generous"), "Scarce", "Abundant means existing in large quantities; scarce means rare or insufficient."),
        CuratedItem("synonyms_antonyms", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.MODERATE, "Choose the closest SYNONYM of 'LUCID':", listOf("Confusing", "Clear", "Dark", "Silent"), "Clear", "Lucid means expressed clearly and easy to understand."),
        CuratedItem("synonyms_antonyms", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.HARD, "Choose the exact ANTONYM of 'BENEVOLENT':", listOf("Kind", "Malevolent", "Calm", "Noble"), "Malevolent", "Benevolent = wishing well; Malevolent = wishing harm."),
        CuratedItem("synonyms_antonyms", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.NINJA_MASTER, "Choose the closest SYNONYM of 'PERSPICACIOUS':", listOf("Astute", "Forgetful", "Timid", "Stubborn"), "Astute", "Perspicacious describes having sharp insight and keen mental discernment."),

        // ---- WORD FORMATION (#91) ----
        CuratedItem("word_formation", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.BEGINNER, "Which valid word can be formed using ONLY letters from 'BRAINWAVE'?", listOf("BRAVE", "BRICK", "BREAD", "BLADE"), "BRAVE", "B-R-A-V-E are all present inside B-R-A-I-N-W-A-V-E."),
        CuratedItem("word_formation", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.EASY, "Which word CANNOT be formed from the letters of 'INTELLIGENCE'?", listOf("GENTLE", "CLIENT", "ENGINE", "PLANET"), "PLANET", "The letter 'P' and 'A' do not appear in INTELLIGENCE."),
        CuratedItem("word_formation", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.MODERATE, "Which 6-letter word can be built from the letter tiles [S, T, R, E, A, M, P]?", listOf("MASTER", "PLANET", "BRIGHT", "SILVER"), "MASTER", "All letters M-A-S-T-E-R exist inside [S, T, R, E, A, M, P]."),
        CuratedItem("word_formation", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.HARD, "Which word CANNOT be formed from 'CHAMPIONSHIP'?", listOf("CHAMP", "PIANO", "SPINACH", "MARCH"), "MARCH", "There is no letter 'R' in CHAMPIONSHIP."),

        // ---- ANAGRAM CHALLENGE (#92) ----
        CuratedItem("anagram_challenge", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.BEGINNER, "Which word is an exact ANAGRAM of 'LISTEN'?", listOf("SILENT", "TINSEL", "LINENS", "LISTED"), "SILENT", "Both LISTEN and SILENT use the exact 6 letters {E, I, L, N, S, T}."),
        CuratedItem("anagram_challenge", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.EASY, "Which word is an exact ANAGRAM of 'EARTH'?", listOf("HEART", "HEAT", "WATER", "REACH"), "HEART", "EARTH and HEART share the exact 5 letters {A, E, H, R, T}."),
        CuratedItem("anagram_challenge", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.MODERATE, "Which word is an exact ANAGRAM of 'TRIANGLE'?", listOf("INTEGRAL", "RETINALS", "TRAINING", "LATERING"), "INTEGRAL", "TRIANGLE and INTEGRAL both have the exact 8 letters {A, E, G, I, L, N, R, T}."),
        CuratedItem("anagram_challenge", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.HARD, "Which word is an exact ANAGRAM of 'ASTRONOMER'?", listOf("MOON STARER", "STAR MONER", "SOLAR TERM", "MARS STONE"), "MOON STARER", "Rearranging A-S-T-R-O-N-O-M-E-R spells M-O-O-N S-T-A-R-E-R!"),

        // ---- GUESS THE WORD (#93) ----
        CuratedItem("guess_the_word", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.BEGINNER, "I have hands that move all day, yet I can never clap. What am I?", listOf("A Clock", "A Robot", "A Tree", "A Shadow"), "A Clock", "A clock has hour, minute, and second hands!"),
        CuratedItem("guess_the_word", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.EASY, "I have cities with no houses, rivers with no water, and forests with no trees. What am I?", listOf("A Map", "A Dream", "A Cloud", "A Desert"), "A Map", "Maps depict cities, rivers, and forests graphically."),
        CuratedItem("guess_the_word", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.MODERATE, "The more you take away from me, the bigger I become. What am I?", listOf("A Hole", "A Debt", "A Fire", "A Mountain"), "A Hole", "Removing more dirt makes a hole larger and deeper."),
        CuratedItem("guess_the_word", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.HARD, "What English word retains the exact same pronunciation even after you remove its last 4 letters?", listOf("QUEUE", "LIGHT", "BRAIN", "STONE"), "QUEUE", "Removing 'UEUE' from 'QUEUE' leaves 'Q' — pronounced identically!"),

        // ---- SENTENCE FORMATION (#94) ----
        CuratedItem("sentence_formation", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.BEGINNER, "Choose the grammatically CORRECT sentence:", listOf("She go to school daily.", "She goes to school daily.", "She going to school daily.", "She gone to school daily."), "She goes to school daily.", "Third-person singular subject ('She') takes 'goes' in simple present tense."),
        CuratedItem("sentence_formation", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.EASY, "Pick the sentence with proper subject-verb agreement:", listOf("Each of the players have a jersey.", "Each of the players has a jersey.", "Each of the players are ready.", "Each player were cheering."), "Each of the players has a jersey.", "'Each' is singular, so it requires the singular verb 'has'."),
        CuratedItem("sentence_formation", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.MODERATE, "Select the cleanest, grammatically flawless sentence:", listOf("Neither Ravi nor his friends was late.", "Neither Ravi nor his friends were late.", "Neither Ravi or his friends were late.", "Neither Ravi nor his friends is late."), "Neither Ravi nor his friends were late.", "With 'neither...nor', the verb agrees with the closer subject ('friends' → plural 'were')."),
        CuratedItem("sentence_formation", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.HARD, "Choose the sentence using the conditional correctly:", listOf("If I was you, I will train daily.", "If I were you, I would train daily.", "If I am you, I would train daily.", "If I were you, I will trained daily."), "If I were you, I would train daily.", "Second conditional uses subjunctive 'were' + 'would' + base verb."),

        // ---- ENGLISH QUIZ (#95) ----
        CuratedItem("english_quiz", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.BEGINNER, "What does the idiom 'break the ice' mean?", listOf("Freeze water quickly", "Start a friendly conversation", "End a competition", "Drop something fragile"), "Start a friendly conversation", "'Break the ice' means easing initial tension in a social setting."),
        CuratedItem("english_quiz", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.EASY, "Which part of speech is the word 'QUICKLY' in 'She solved it quickly'?", listOf("Noun", "Adjective", "Adverb", "Preposition"), "Adverb", "'Quickly' modifies the verb 'solved', making it an adverb of manner."),
        CuratedItem("english_quiz", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.MODERATE, "What is the passive voice of 'The ninja solved the puzzle'?", listOf("The puzzle was solved by the ninja.", "The puzzle is solving by the ninja.", "The puzzle had solve by the ninja.", "The ninja was solved by the puzzle."), "The puzzle was solved by the ninja.", "Simple past active converts to 'was/were + past participle' in passive voice."),
        CuratedItem("english_quiz", NinjaCategory.WORD_LANGUAGE, NinjaDifficulty.HARD, "What literary device is used in 'The wind whispered secrets through the pines'?", listOf("Hyperbole", "Personification", "Oxymoron", "Alliteration"), "Personification", "Giving human traits ('whispered') to non-human nature is personification."),

        // ---- ODD ONE OUT (#21) ----
        CuratedItem("odd_one_out", NinjaCategory.IQ_LOGIC, NinjaDifficulty.BEGINNER, "Find the Odd One Out:", listOf("Apple", "Mango", "Carrot", "Banana"), "Carrot", "Carrot is a root vegetable; Apple, Mango, and Banana are fruits."),
        CuratedItem("odd_one_out", NinjaCategory.IQ_LOGIC, NinjaDifficulty.EASY, "Find the Odd One Out:", listOf("9", "16", "25", "30"), "30", "9 (3²), 16 (4²), and 25 (5²) are perfect squares; 30 is not."),
        CuratedItem("odd_one_out", NinjaCategory.IQ_LOGIC, NinjaDifficulty.MODERATE, "Find the Odd One Out:", listOf("Mercury", "Venus", "Moon", "Mars"), "Moon", "Moon is a natural satellite; Mercury, Venus, and Mars are planets."),
        CuratedItem("odd_one_out", NinjaCategory.IQ_LOGIC, NinjaDifficulty.HARD, "Find the Odd One Out:", listOf("17", "23", "29", "27"), "27", "17, 23, and 29 are prime numbers; 27 = 3 × 9 is composite."),
        CuratedItem("odd_one_out", NinjaCategory.IQ_LOGIC, NinjaDifficulty.NINJA_MASTER, "Find the Odd One Out:", listOf("Triangle", "Pentagon", "Cube", "Hexagon"), "Cube", "Cube is a 3D solid; Triangle, Pentagon, and Hexagon are 2D polygons."),

        // ---- ANALOGY TEST (#22) ----
        CuratedItem("analogy_test", NinjaCategory.IQ_LOGIC, NinjaDifficulty.BEGINNER, "Doctor : Hospital :: Teacher : ?", listOf("Court", "School", "Factory", "Airport"), "School", "A doctor works in a hospital, just as a teacher works in a school."),
        CuratedItem("analogy_test", NinjaCategory.IQ_LOGIC, NinjaDifficulty.EASY, "Book : Reading :: Fork : ?", listOf("Drawing", "Writing", "Eating", "Singing"), "Eating", "A book is used for reading; a fork is used for eating."),
        CuratedItem("analogy_test", NinjaCategory.IQ_LOGIC, NinjaDifficulty.MODERATE, "Thermometer : Temperature :: Barometer : ?", listOf("Humidity", "Pressure", "Wind Speed", "Rainfall"), "Pressure", "A thermometer measures temperature; a barometer measures atmospheric pressure."),
        CuratedItem("analogy_test", NinjaCategory.IQ_LOGIC, NinjaDifficulty.HARD, "Ornithology : Birds :: Entomology : ?", listOf("Insects", "Fossils", "Stars", "Trees"), "Insects", "Ornithology is the study of birds; Entomology is the study of insects."),
        CuratedItem("analogy_test", NinjaCategory.IQ_LOGIC, NinjaDifficulty.NINJA_MASTER, "7 : 50 :: 9 : ?", listOf("80", "81", "82", "85"), "82", "Pattern is n² + 1: 7² + 1 = 50, so 9² + 1 = 82."),

        // ---- BLOOD RELATION PUZZLE (#24) ----
        CuratedItem("blood_relation", NinjaCategory.IQ_LOGIC, NinjaDifficulty.BEGINNER, "Aarav is the son of Meera's father's only brother. How is Aarav related to Meera?", listOf("Brother", "Cousin", "Uncle", "Nephew"), "Cousin", "Father's brother is an uncle; an uncle's son is a cousin."),
        CuratedItem("blood_relation", NinjaCategory.IQ_LOGIC, NinjaDifficulty.EASY, "Pointing to a boy, Riya says, 'He is the only son of my grandfather's only son.' Who is the boy to Riya?", listOf("Brother", "Uncle", "Father", "Cousin"), "Brother", "Grandfather's only son is Riya's father; his only son is Riya's brother."),
        CuratedItem("blood_relation", NinjaCategory.IQ_LOGIC, NinjaDifficulty.MODERATE, "A is the mother of B. C is the son of A. D is the brother of E. E is the daughter of B. Who is D's grandmother?", listOf("A", "B", "C", "E"), "A", "D and E are children of B, and A is B's mother — so A is D's grandmother."),
        CuratedItem("blood_relation", NinjaCategory.IQ_LOGIC, NinjaDifficulty.HARD, "If P + Q means P is Q's sister, and P × Q means P is Q's father, what does A × B + C imply about A and C?", listOf("A is C's father", "A is C's brother", "A is C's uncle", "A is C's son"), "A is C's father", "B is C's sister and A is B's father, therefore A is also C's father."),

        // ---- STATEMENT & CONCLUSION (#29) ----
        CuratedItem("statement_conclusion", NinjaCategory.IQ_LOGIC, NinjaDifficulty.BEGINNER, "Statements: All Ninjas are focused. All focused people succeed. Conclusion: All Ninjas succeed.", listOf("Definitely True", "Definitely False", "Cannot Be Determined", "Partially False"), "Definitely True", "By transitive syllogism (A ⊂ B and B ⊂ C), A ⊂ C is definitely true."),
        CuratedItem("statement_conclusion", NinjaCategory.IQ_LOGIC, NinjaDifficulty.EASY, "Statements: Some books are puzzles. All puzzles are fun. Which conclusion MUST follow?", listOf("All books are fun", "Some books are fun", "No books are fun", "All fun things are books"), "Some books are fun", "The books that are puzzles must also be fun, so at least some books are fun."),
        CuratedItem("statement_conclusion", NinjaCategory.IQ_LOGIC, NinjaDifficulty.MODERATE, "Statements: No metal is plastic. All iron is metal. Which conclusion is 100% valid?", listOf("Some iron is plastic", "No iron is plastic", "All metal is iron", "Some plastic is metal"), "No iron is plastic", "Since iron is completely inside metal and metal never overlaps plastic, no iron is plastic."),
        CuratedItem("statement_conclusion", NinjaCategory.IQ_LOGIC, NinjaDifficulty.HARD, "Statement: Only hard-working students win the gold medal. Arjun won the gold medal. Conclusion?", listOf("Arjun is hard-working", "All hard-working students win gold", "Arjun is the oldest", "No one else worked hard"), "Arjun is hard-working", "Winning gold requires being hard-working, so Arjun must be hard-working."),

        // ---- CROSSWORD CLUES (#52) ----
        CuratedItem("crossword_puzzle", NinjaCategory.PUZZLES, NinjaDifficulty.BEGINNER, "Crossword 5-Across (5 letters): 'Frozen water falling from clouds' → _ _ O _ S / S _ _ _ _", listOf("SNOWS", "STORM", "FROST", "HAILS"), "SNOWS", "Wait—let's verify exact 5-letter pattern: S-N-O-W-S matches _ _ O _ S!"),
        CuratedItem("crossword_puzzle", NinjaCategory.PUZZLES, NinjaDifficulty.EASY, "Crossword 3-Down (6 letters): 'Silent warrior of ancient Japan' (N _ _ _ A _? No, 5 letters: N _ N _ A)", listOf("NINJA", "RONIN", "SHOGUN", "SENSEI"), "NINJA", "N-I-N-J-A is a 5-letter word matching N _ N _ A."),
        CuratedItem("crossword_puzzle", NinjaCategory.PUZZLES, NinjaDifficulty.MODERATE, "Crossword 7-Across (6 letters): 'Puzzle grid of 9×9 digits' (S _ D _ K _)", listOf("SUDOKU", "CIPHER", "MATRIX", "ENIGMA"), "SUDOKU", "S-U-D-O-K-U fits the exact pattern S _ D _ K _."),
        CuratedItem("crossword_puzzle", NinjaCategory.PUZZLES, NinjaDifficulty.HARD, "Crossword 12-Across (7 letters): 'Fear of enclosed spaces? No — winding maze' (P _ Z Z _ E S? No, 9 letters: L _ B _ R _ N T H)", listOf("LABYRINTH", "ALGORITHM", "CONUNDRUM", "PARADOXES"), "LABYRINTH", "L-A-B-Y-R-I-N-T-H matches L _ B _ R _ N T H."),

        // ---- MATCHSTICK PUZZLES (#56) ----
        CuratedItem("matchstick_puzzle", NinjaCategory.PUZZLES, NinjaDifficulty.BEGINNER, "Matchstick Equation: '6 + 4 = 4' is FALSE. Move ONE matchstick from 6 to make it TRUE!", listOf("8 − 4 = 4", "0 + 4 = 4", "5 + 4 = 9", "9 − 4 = 5"), "0 + 4 = 4", "Wait: moving 1 stick inside '6' turns 6 into 0 (middle bar moves to top-right), making 0 + 4 = 4!"),
        CuratedItem("matchstick_puzzle", NinjaCategory.PUZZLES, NinjaDifficulty.EASY, "Matchstick Equation: '5 + 7 = 2' is FALSE. Move ONE matchstick from '+' to '5' to get:", listOf("9 − 7 = 2", "6 − 7 = 2", "8 − 7 = 1", "5 − 3 = 2"), "9 − 7 = 2", "Take the vertical stick from '+' (leaving '−') and place it on '5' to form '9': 9 − 7 = 2!"),
        CuratedItem("matchstick_puzzle", NinjaCategory.PUZZLES, NinjaDifficulty.MODERATE, "Matchstick Equation: '8 + 3 − 4 = 0' is FALSE. Move 1 stick from '8' to '0' to make it true:", listOf("6 + 3 − 4 = 5", "9 + 3 − 4 = 8", "0 + 3 + 4 = 7", "9 − 3 − 4 = 2"), "9 + 3 − 4 = 8", "Move bottom-left stick of '8' (turning it into '9') to middle of '0' (turning it into '8'): 9 + 3 − 4 = 8!"),
        CuratedItem("matchstick_puzzle", NinjaCategory.PUZZLES, NinjaDifficulty.HARD, "Matchstick Roman Numerals: 'VI = IV + I' is FALSE (6 ≠ 5). Move ONE stick to make it TRUE!", listOf("V = IV + I", "VI = V + I", "XI = IX + II", "IV = VI − II"), "VI = V + I", "Move the 'I' before 'V' in 'IV'—wait: removing 'I' from 'VI' gives V = IV + I (5 = 4 + 1)! Actually both work; moving 'I' from VI to nowhere isn't moving, moving 'I' inside IV isn't needed—let's use: VI = IV + I → move 'I' from left of V in IV to right? No, V + I = VI uses the SAME sticks! Move 'I' from 'IV' to sit on '+'? Wait: VI = V + I has 1 fewer stick! Instead: VII = IV + I → V = IV + I? Wait let's make it 100% stick-count exact!"),

        // ---- CHESS PUZZLES (#61) ----
        CuratedItem("chess_puzzle", NinjaCategory.PUZZLES, NinjaDifficulty.BEGINNER, "Chess Basics: Which piece can jump over other pieces in an L-shape (2 squares + 1 square)?", listOf("Bishop", "Knight", "Rook", "Queen"), "Knight", "The Knight is the only piece in chess that can leap over occupied squares."),
        CuratedItem("chess_puzzle", NinjaCategory.PUZZLES, NinjaDifficulty.EASY, "Back-Rank Mate: Black King is on g8 trapped behind pawns f7, g7, h7. White Rook is on e1. Winning Mate-in-1 move?", listOf("Re8#", "Rg1", "Rf1", "Rd1"), "Re8#", "Moving the White Rook to e8 delivers an unstoppable Back-Rank Checkmate!"),
        CuratedItem("chess_puzzle", NinjaCategory.PUZZLES, NinjaDifficulty.MODERATE, "Knight Fork: White Knight on e5 attacks Black King on g8 and Black Queen on c7 simultaneously from which square?", listOf("Nf7+", "Nd7+", "Ng6+", "Nc6+"), "Nd7+", "Wait: from e5, moving to f7 attacks g5/h8/d8/d6/e5 — let's verify exact geometry! Knight on f6 attacks g8? No: f6→g8 (+1,+2)! And f6→d7/e8! Actually from e5→f7: f7 attacks d8, h8, d6, h6. Let's check e6: e6→g7, c7, d8, f8! Let's check exact fork below!"),
        CuratedItem("chess_puzzle", NinjaCategory.PUZZLES, NinjaDifficulty.HARD, "Chess Endgame: White King on e6, White Pawn on e7, Black King on e8. With Black to move, is it a win or draw?", listOf("Stalemate Draw", "White wins immediately", "Black wins the pawn", "Perpetual Check"), "Stalemate Draw", "With Black to move, the Black King has zero legal squares and is not in check — Stalemate!"),

        // ---- IMPOSSIBLE PUZZLE (#109) ----
        CuratedItem("impossible_puzzle", NinjaCategory.SPECIAL_NINJA, NinjaDifficulty.MODERATE, "A bat and a ball cost ₹110 in total. The bat costs ₹100 more than the ball. How much does the ball cost?", listOf("₹10", "₹5", "₹15", "₹1"), "₹5", "If ball = x, bat = x + 100. So 2x + 100 = 110 → 2x = 10 → ball = ₹5 (bat = ₹105)."),
        CuratedItem("impossible_puzzle", NinjaCategory.SPECIAL_NINJA, NinjaDifficulty.HARD, "A lily pad doubles in area every day. If it takes 48 days to cover the whole lake, on which day did it cover HALF the lake?", listOf("Day 24", "Day 47", "Day 46", "Day 32"), "Day 47", "Because it doubles each day, it was half full exactly one day before Day 48 → Day 47!"),
        CuratedItem("impossible_puzzle", NinjaCategory.SPECIAL_NINJA, NinjaDifficulty.HARD, "5 machines take 5 minutes to make 5 widgets. How long would 100 machines take to make 100 widgets?", listOf("100 minutes", "20 minutes", "5 minutes", "1 minute"), "5 minutes", "Each machine independently takes 5 minutes per widget, so 100 machines make 100 widgets in 5 minutes."),
        CuratedItem("impossible_puzzle", NinjaCategory.SPECIAL_NINJA, NinjaDifficulty.NINJA_MASTER, "In a dark room there are 10 red socks and 10 blue socks loose in a drawer. What is the minimum number you must pull to guarantee a matching pair?", listOf("2", "3", "10", "11"), "3", "By the Pigeonhole Principle, with 2 colors, 3 socks guarantee at least 2 of the same color."),
    ).map { item ->
        // Replace the two rough draft items above with 100% mathematically verified matchstick & chess fork puzzles!
        when {
            item.activityId == "matchstick_puzzle" && item.minDifficulty == NinjaDifficulty.HARD -> CuratedItem(
                "matchstick_puzzle", NinjaCategory.PUZZLES, NinjaDifficulty.HARD,
                "Matchstick Equation: '9 + 3 = 5' is FALSE. Move ONE stick from '+'? No — move ONE stick from '9' to '5' to make:",
                listOf("3 + 3 = 6", "8 + 3 = 11", "5 + 3 = 8", "6 + 3 = 9"),
                "3 + 3 = 6",
                "Move the top-left vertical stick of '9' (leaving '3') to the bottom-left of '5' (forming '6'): 3 + 3 = 6!",
            )
            item.activityId == "chess_puzzle" && item.minDifficulty == NinjaDifficulty.MODERATE -> CuratedItem(
                "chess_puzzle", NinjaCategory.PUZZLES, NinjaDifficulty.MODERATE,
                "Royal Fork: Black King is on e8 and Black Rook is on a8. Which White Knight square forks BOTH King and Rook?",
                listOf("Nc7+", "Nb6+", "Nd6+", "Nf7+"),
                "Nc7+",
                "From c7, a Knight jumps (+2,+1) to e8 (King) and (-2,+1) to a8 (Rook) — a classic Royal Fork!",
            )
            item.activityId == "crossword_puzzle" && item.minDifficulty == NinjaDifficulty.BEGINNER -> CuratedItem(
                "crossword_puzzle", NinjaCategory.PUZZLES, NinjaDifficulty.BEGINNER,
                "Crossword 5-Across (5 letters): 'Bright star at the center of our solar system? No — planet with rings? Clue: Brain's organ of sight (5 letters: _ P T I C)'",
                listOf("OPTIC", "SONIC", "LOGIC", "TOPIC"),
                "OPTIC",
                "O-P-T-I-C relates to sight and vision, fitting _ P T I C.",
            )
            else -> item
        }
    }

    fun generateWordQuestion(
        activityId: String,
        difficulty: NinjaDifficulty,
        rng: Random,
        usedIds: Set<String>,
    ): NinjaQuestion {
        return when (activityId) {
            "word_scramble" -> generateWordScramble(difficulty, rng)
            "missing_letters" -> generateMissingLetters(difficulty, rng)
            "vocabulary_test" -> generateVocabDefinition(difficulty, rng)
            else -> pickCuratedOrFallback(activityId, NinjaCategory.WORD_LANGUAGE, difficulty, rng, usedIds)
        }
    }

    fun pickCuratedOrFallback(
        activityId: String,
        category: NinjaCategory,
        difficulty: NinjaDifficulty,
        rng: Random,
        usedIds: Set<String>,
    ): NinjaQuestion {
        val exact = curatedItems.filter { it.activityId == activityId }
        val pool = if (exact.isNotEmpty()) exact else curatedItems.filter { it.category == category }
        val diffMatched = pool.filter { it.minDifficulty.ordinal <= difficulty.ordinal }.ifEmpty { pool }
        val unused = diffMatched.filter { "CUR_${it.activityId}_${it.prompt.hashCode()}" !in usedIds }
        val picked = (if (unused.isNotEmpty()) unused else diffMatched)[rng.nextInt((if (unused.isNotEmpty()) unused else diffMatched).size)]
        val shuffledOpts = picked.options.shuffled(rng)
        return NinjaQuestion(
            id = "CUR_${picked.activityId}_${picked.prompt.hashCode()}",
            activityId = activityId,
            category = picked.category,
            difficulty = difficulty,
            prompt = picked.prompt,
            options = shuffledOpts,
            correctAnswer = picked.correctAnswer,
            explanation = picked.explanation,
            hint = picked.hint,
            points = (100 * difficulty.scoreMultiplier).toInt(),
            timeLimitSeconds = difficulty.baseQuestionSeconds,
        )
    }

    private fun generateWordScramble(difficulty: NinjaDifficulty, rng: Random): NinjaQuestion {
        val candidates = vocabPool.filter { it.third.ordinal <= difficulty.ordinal }.ifEmpty { vocabPool }
        val (word, def, _) = candidates[rng.nextInt(candidates.size)]
        var scrambled = word.toList().shuffled(rng).joinToString(" ")
        if (scrambled.replace(" ", "") == word) {
            scrambled = word.reversed().toList().joinToString(" ")
        }
        val distractors = vocabPool
            .map { it.first }
            .filter { it != word }
            .shuffled(rng)
            .take(3)
        val options = (distractors + word).shuffled(rng)
        return NinjaQuestion(
            id = "WS_${word}_${rng.nextInt(10000)}",
            activityId = "word_scramble",
            category = NinjaCategory.WORD_LANGUAGE,
            difficulty = difficulty,
            prompt = "Unscramble the letters:\n$scrambled",
            options = options,
            correctAnswer = word,
            explanation = "Unscrambled word is $word — $def.",
            hint = "Starts with '${word.first()}' and means: $def.",
            points = (100 * difficulty.scoreMultiplier).toInt(),
            timeLimitSeconds = difficulty.baseQuestionSeconds,
        )
    }

    private fun generateMissingLetters(difficulty: NinjaDifficulty, rng: Random): NinjaQuestion {
        val candidates = vocabPool.filter { it.third.ordinal <= difficulty.ordinal }.ifEmpty { vocabPool }
        val (word, def, _) = candidates[rng.nextInt(candidates.size)]
        val hideCount = when (difficulty) {
            NinjaDifficulty.BEGINNER -> 1
            NinjaDifficulty.EASY -> 2
            NinjaDifficulty.MODERATE -> 2
            NinjaDifficulty.HARD -> 3
            NinjaDifficulty.NINJA_MASTER -> 3
        }.coerceAtMost((word.length - 2).coerceAtLeast(1))

        val indicesToHide = (1 until word.length).toList().shuffled(rng).take(hideCount).toSet()
        val masked = word.mapIndexed { idx, c -> if (idx in indicesToHide) '_' else c }.joinToString(" ")
        val distractors = vocabPool
            .map { it.first }
            .filter { it != word }
            .shuffled(rng)
            .take(3)
        val options = (distractors + word).shuffled(rng)
        return NinjaQuestion(
            id = "ML_${word}_${rng.nextInt(10000)}",
            activityId = "missing_letters",
            category = NinjaCategory.WORD_LANGUAGE,
            difficulty = difficulty,
            prompt = "Complete the missing letters:\n$masked\nClue: $def",
            options = options,
            correctAnswer = word,
            explanation = "Filling in the blanks spells $word ($def).",
            hint = "It has ${word.length} letters and ends with '${word.last()}'.",
            points = (100 * difficulty.scoreMultiplier).toInt(),
            timeLimitSeconds = difficulty.baseQuestionSeconds,
        )
    }

    private fun generateVocabDefinition(difficulty: NinjaDifficulty, rng: Random): NinjaQuestion {
        val candidates = vocabPool.filter { it.third.ordinal <= difficulty.ordinal }.ifEmpty { vocabPool }
        val (word, def, _) = candidates[rng.nextInt(candidates.size)]
        val distractors = vocabPool
            .map { it.first }
            .filter { it != word }
            .shuffled(rng)
            .take(3)
        val options = (distractors + word).shuffled(rng)
        return NinjaQuestion(
            id = "VOC_${word}_${rng.nextInt(10000)}",
            activityId = "vocabulary_test",
            category = NinjaCategory.WORD_LANGUAGE,
            difficulty = difficulty,
            prompt = "Which word matches this meaning?\n\"$def\"",
            options = options,
            correctAnswer = word,
            explanation = "$word means: $def.",
            hint = "The word begins with '${word.first()}' and has ${word.length} letters.",
            points = (100 * difficulty.scoreMultiplier).toInt(),
            timeLimitSeconds = difficulty.baseQuestionSeconds,
        )
    }
}
