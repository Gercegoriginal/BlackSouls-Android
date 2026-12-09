# Black Souls Android Port Patch (by Gerceg)
# Runs safely on main engine thread via Graphics.update

module BsPort
  ACH_FILE = File.join(File.dirname(__FILE__), "bs_achievements.json")
  @hooked = false
  @tick = 0
  @unlocked = {}

  ACHIEVEMENTS = [
    ["first_step",     "Пробуждение в тумане",      "Начать путь в мире Black Souls"],
    ["name_chosen",    "Имя заблудшего",            "Ввести имя главного героя"],
    ["first_save",     "У костра",                  "Сохранить игру у костра"],
    ["first_battle",   "Первая кровь",              "Вступить в первый бой"],
    ["first_victory",  "Выживший",                  "Одержать первую победу"],
    ["souls_1000",     "Собиратель душ I",          "Накопить 1 000 душ"],
    ["souls_10000",    "Собиратель душ II",         "Накопить 10 000 душ"],
    ["souls_50000",    "Собиратель душ III",        "Накопить 50 000 душ"],
    ["souls_100000",   "Повелитель душ",            "Накопить 100 000 душ"],
    ["lvl_5",          "Закалка I",                 "Достичь 5 уровня"],
    ["lvl_10",         "Закалка II",                "Достичь 10 уровня"],
    ["lvl_20",         "Закалка III",               "Достичь 20 уровня"],
    ["lvl_35",         "Ветеран тумана",            "Достичь 35 уровня"],
    ["lvl_50",         "Нежить-ветеран",            "Достичь 50 уровня"],
    ["lvl_75",         "Полубог",                   "Достичь 75 уровня"],
    ["lvl_99",         "Предел силы",               "Достичь 99 уровня"],
    ["steps_100",      "Первые шаги",               "Пройти 100 шагов"],
    ["steps_1000",     "Странник",                  "Пройти 1 000 шагов"],
    ["steps_5000",     "Исследователь",             "Пройти 5 000 шагов"],
    ["steps_15000",    "Неутомимый путник",         "Пройти 15 000 шагов"],
    ["time_1h",        "Час во тьме",               "Провести в игре 1 час"],
    ["time_5h",        "Пять часов безумия",        "Провести в игре 5 часов"],
    ["time_10h",       "Глубокое погружение",       "Провести в игре 10 часов"],
    ["time_20h",       "Пленник сказки",            "Провести в игре 20 часов"],
    ["items_10",       "Барахольщик I",             "Собрать 10 разных предметов"],
    ["items_30",       "Барахольщик II",            "Собрать 30 разных предметов"],
    ["items_60",       "Коллекционер",              "Собрать 60 разных предметов"],
    ["weapons_5",      "Арсенал I",                 "Собрать 5 видов оружия"],
    ["weapons_15",     "Арсенал II",                "Собрать 15 видов оружия"],
    ["weapons_30",     "Мастер клинка",             "Собрать 30 видов оружия"],
    ["armors_5",       "Защита I",                  "Собрать 5 элементов брони"],
    ["armors_15",      "Защита II",                 "Собрать 15 элементов брони"],
    ["armors_30",      "Непробиваемый",             "Собрать 30 элементов брони"],
    ["party_2",        "Не один в темноте",         "Принять спутника в отряд"],
    ["party_3",        "Отряд обречённых",          "Собрать 3 персонажей в отряде"],
    ["party_4",        "Полный состав",             "Собрать полный отряд из 4 героев"],
    ["battles_10",     "Охотник I",                 "Провести 10 боёв"],
    ["battles_50",     "Охотник II",                "Провести 50 боёв"],
    ["battles_150",    "Жнец",                      "Провести 150 боёв"],
    ["battles_300",    "Воплощение битвы",          "Провести 300 боёв"],
    ["saves_5",        "Осторожность",              "Сохраниться 5 раз"],
    ["saves_25",       "Привычка к костру",         "Сохраниться 25 раз"],
    ["saves_50",       "Хранитель пламени",         "Сохраниться 50 раз"],
    ["hp_500",         "Крепкое тело I",            "Достичь 500 макс. HP"],
    ["hp_1500",        "Крепкое тело II",           "Достичь 1 500 макс. HP"],
    ["hp_5000",        "Титаническая плоть",        "Достичь 5 000 макс. HP"],
    ["mp_200",         "Тайное знание I",           "Достичь 200 макс. MP"],
    ["mp_500",         "Тайное знание II",          "Достичь 500 макс. MP"],
    ["atk_100",        "Сокрушитель I",             "Достичь 100 силы атаки"],
    ["atk_300",        "Сокрушитель II",            "Достичь 300 силы атаки"],
    ["atk_700",        "Клинок рока",               "Достичь 700 силы атаки"],
    ["def_100",        "Бастион I",                 "Достичь 100 защиты"],
    ["def_300",        "Бастион II",                "Достичь 300 защиты"],
    ["mat_100",        "Чародей I",                 "Достичь 100 магической атаки"],
    ["mat_300",        "Чародей II",                "Достичь 300 магической атаки"],
    ["agi_100",        "Тень",                      "Достичь 100 ловкости"],
    ["luk_100",        "Любимец судьбы",            "Достичь 100 удачи"],
    ["skills_10",      "Ученик",                    "Изучить 10 навыков"],
    ["skills_25",      "Магистр",                   "Изучить 25 навыков"],
    ["skills_50",      "Всезнающий",                "Изучить 50 навыков"],
    ["rich_equip",     "Полная экипировка",         "Заполнить все слоты экипировки героя"],
    ["deep_explore",   "Забытые тропы",             "Посетить 10 разных локаций"],
    ["world_walker",   "Знаток королевства",        "Посетить 25 разных локаций"],
    ["cartographer",   "Картограф тумана",          "Посетить 50 разных локаций"],
    ["true_hunter",    "Властелин Black Souls",     "Открыть 50 других достижений"]
  ]

  @maps_visited = {}

  def self.load_state
    return unless File.exist?(ACH_FILE)
    data = File.read(ACH_FILE)
    data.scan(/"([a-z0-9_]+)"\s*:\s*true/) { |m| @unlocked[m[0]] = true }
  rescue StandardError
  end

  def self.save_state
    lines = @unlocked.keys.sort.map { |k| "  \"#{k}\": true" }
    File.write(ACH_FILE, "{\n#{lines.join(",\n")}\n}\n")
  rescue StandardError
  end

  def self.unlock(id)
    return if @unlocked[id]
    @unlocked[id] = true
    save_state
  end

  def self.install_hooks
    return if @hooked
    @hooked = true
    load_state

    # Английский ввод имени (убираем хирагану и катакану)
    if defined?(Window_NameInput)
      Window_NameInput.class_eval do
        def table
          return [LATIN1, LATIN2]
        end
      end
    end
  rescue StandardError
  end

  def self.check_progress
    return unless defined?($game_party) && $game_party && defined?($game_system) && $game_system
    unlock("first_step") if defined?($game_map) && $game_map && $game_map.map_id > 0

    if defined?($game_map) && $game_map && $game_map.map_id > 0
      @maps_visited[$game_map.map_id] = true
      mc = @maps_visited.size
      unlock("deep_explore") if mc >= 10
      unlock("world_walker") if mc >= 25
      unlock("cartographer") if mc >= 50
    end

    gold = $game_party.gold rescue 0
    unlock("souls_1000")   if gold >= 1000
    unlock("souls_10000")  if gold >= 10000
    unlock("souls_50000")  if gold >= 50000
    unlock("souls_100000") if gold >= 100000

    steps = $game_party.steps rescue 0
    unlock("steps_100")   if steps >= 100
    unlock("steps_1000")  if steps >= 1000
    unlock("steps_5000")  if steps >= 5000
    unlock("steps_15000") if steps >= 15000

    saves = $game_system.save_count rescue 0
    unlock("first_save") if saves >= 1
    unlock("saves_5")    if saves >= 5
    unlock("saves_25")   if saves >= 25
    unlock("saves_50")   if saves >= 50

    battles = $game_system.battle_count rescue 0
    unlock("first_battle")  if battles >= 1
    unlock("first_victory") if battles >= 1 && !(defined?(Scene_Battle) && SceneManager.scene_is?(Scene_Battle))
    unlock("battles_10")    if battles >= 10
    unlock("battles_50")    if battles >= 50
    unlock("battles_150")   if battles >= 150
    unlock("battles_300")   if battles >= 300

    secs = Graphics.frame_count / [Graphics.frame_rate, 1].max rescue 0
    unlock("time_1h")  if secs >= 3600
    unlock("time_5h")  if secs >= 18000
    unlock("time_10h") if secs >= 36000
    unlock("time_20h") if secs >= 72000

    items_n   = ($game_party.items.size rescue 0)
    weapons_n = ($game_party.weapons.size rescue 0)
    armors_n  = ($game_party.armors.size rescue 0)
    unlock("items_10")   if items_n >= 10
    unlock("items_30")   if items_n >= 30
    unlock("items_60")   if items_n >= 60
    unlock("weapons_5")  if weapons_n >= 5
    unlock("weapons_15") if weapons_n >= 15
    unlock("weapons_30") if weapons_n >= 30
    unlock("armors_5")   if armors_n >= 5
    unlock("armors_15")  if armors_n >= 15
    unlock("armors_30")  if armors_n >= 30

    members = ($game_party.members rescue [])
    unlock("party_2") if members.size >= 2
    unlock("party_3") if members.size >= 3
    unlock("party_4") if members.size >= 4

    leader = members[0]
    if leader
      unlock("name_chosen") if leader.name && !leader.name.empty?
      lvl = leader.level rescue 1
      unlock("lvl_5")  if lvl >= 5
      unlock("lvl_10") if lvl >= 10
      unlock("lvl_20") if lvl >= 20
      unlock("lvl_35") if lvl >= 35
      unlock("lvl_50") if lvl >= 50
      unlock("lvl_75") if lvl >= 75
      unlock("lvl_99") if lvl >= 99

      unlock("hp_500")  if (leader.mhp rescue 0) >= 500
      unlock("hp_1500") if (leader.mhp rescue 0) >= 1500
      unlock("hp_5000") if (leader.mhp rescue 0) >= 5000
      unlock("mp_200")  if (leader.mmp rescue 0) >= 200
      unlock("mp_500")  if (leader.mmp rescue 0) >= 500
      unlock("atk_100") if (leader.atk rescue 0) >= 100
      unlock("atk_300") if (leader.atk rescue 0) >= 300
      unlock("atk_700") if (leader.atk rescue 0) >= 700
      unlock("def_100") if (leader.def rescue 0) >= 100
      unlock("def_300") if (leader.def rescue 0) >= 300
      unlock("mat_100") if (leader.mat rescue 0) >= 100
      unlock("mat_300") if (leader.mat rescue 0) >= 300
      unlock("agi_100") if (leader.agi rescue 0) >= 100
      unlock("luk_100") if (leader.luk rescue 0) >= 100

      sk = (leader.skills.size rescue 0)
      unlock("skills_10") if sk >= 10
      unlock("skills_25") if sk >= 25
      unlock("skills_50") if sk >= 50

      eq = (leader.equips rescue [])
      unlock("rich_equip") if eq.size >= 4 && eq.compact.size == eq.size
    end

    unlock("true_hunter") if @unlocked.size >= 50
  rescue StandardError
  end

  def self.tick
    install_hooks if !@hooked && defined?(Window_NameInput)
    @tick += 1
    check_progress if (@tick % 120) == 1
  rescue StandardError
  end
end

class << Graphics
  alias_method :__bs_port_update, :update unless method_defined?(:__bs_port_update)
  def update
    BsPort.tick
    __bs_port_update
  end
end
