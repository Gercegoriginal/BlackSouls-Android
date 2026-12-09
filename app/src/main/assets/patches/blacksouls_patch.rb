# Black Souls Android Port Patch (by Gerceg)

module BsPort
  ACH_FILE = File.join(File.dirname(__FILE__), "bs_achievements.json")
  WIDE_FILE = File.join(File.dirname(__FILE__), "bs_wide.txt")
  FPS_FILE  = File.join(File.dirname(__FILE__), "bs_fps.txt")
  @fps_frames = 0
  @fps_last = Time.now
  BS_EN1 = [
    "A","B","C","D","E","a","b","c","d","e",
    "F","G","H","I","J","f","g","h","i","j",
    "K","L","M","N","O","k","l","m","n","o",
    "P","Q","R","S","T","p","q","r","s","t",
    "U","V","W","X","Y","u","v","w","x","y",
    "Z","[","]","^","_","z","{","}","|","~",
    "0","1","2","3","4","!","#","$","%","&",
    "5","6","7","8","9","(",")","*","+","-",
    "/","=","@","<",">",":"," "," ","RU","OK"
  ]
  BS_EN2 = [
    "А","Б","В","Г","Д","а","б","в","г","д",
    "Е","Ё","Ж","З","И","е","ё","ж","з","и",
    "Й","К","Л","М","Н","й","к","л","м","н",
    "О","П","Р","С","Т","о","п","р","с","т",
    "У","Ф","Х","Ц","Ч","у","ф","х","ц","ч",
    "Ш","Щ","Ъ","Ы","Ь","ш","щ","ъ","ы","ь",
    "Э","Ю","Я",".",",","э","ю","я","!","?",
    "0","1","2","3","4","5","6","7","8","9",
    "-","_","(",")","'",":"," "," ","EN","OK"
  ]
  @last_wide = nil
  @hooked = false
  @tick = 0
  @unlocked = {}
  @maps_visited = {}
  @was_in_battle = false

  def self.input_window_class; @input_window_class; end

  def self.load_state
    @unlocked = {}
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
    # Если файл удалили кнопкой "Сбросить" в меню — синхронизируемся
    @unlocked.clear unless File.exist?(ACH_FILE)
    return if @unlocked[id]
    @unlocked[id] = true
    save_state
  end

  def self.install_hooks
    return if @hooked
    @hooked = true
    load_state

    # Полная замена кастомного окна ввода (убираем Hiragana/Katakana и HS/FS)
    if defined?(Scene_Name) && defined?(Window_Selectable) && defined?(Window_NameEdit)
      @input_window_class = Class.new(Window_Selectable) do
        def initialize(edit_window)
          x = edit_window.x
          y = edit_window.y + edit_window.height + 8
          w = edit_window.width
          h = fitting_height(9)
          super(x, y, w, h)
          @edit_window = edit_window
          @page = 0
          @index = 0
          refresh
          update_cursor
          activate
        end

        def table
          [BsPort::BS_EN1, BsPort::BS_EN2]
        end

        def character
          @index < 88 ? table[@page][@index] : ""
        end

        def is_page_change?
          @index == 88
        end

        def is_ok?
          @index == 89
        end

        def item_rect(index)
          col = index % 10
          row = index / 10
          gap = 12
          cw = (contents.width - gap) / 10
          x = col * cw + (col >= 5 ? gap : 0)
          Rect.new(x, row * line_height, cw, line_height)
        end

        def refresh
          contents.clear
          change_color(normal_color)
          90.times { |i| draw_text(item_rect(i), table[@page][i], 1) }
        end

        def update_cursor
          cursor_rect.set(item_rect(@index))
        end

        def cursor_movable?
          active
        end

        def cursor_down(wrap)
          @index = (@index + 10) % 90 if @index < 80 || wrap
        end

        def cursor_up(wrap)
          @index = (@index + 80) % 90 if @index >= 10 || wrap
        end

        def cursor_right(wrap)
          if @index % 10 < 9
            @index += 1
          elsif wrap
            @index -= 9
          end
        end

        def cursor_left(wrap)
          if @index % 10 > 0
            @index -= 1
          elsif wrap
            @index += 9
          end
        end

        def cursor_pagedown
          @page = (@page + 1) % table.size
          refresh
        end

        def cursor_pageup
          @page = (@page + table.size - 1) % table.size
          refresh
        end

        def process_cursor_move
          last_page = @page
          super
          update_cursor
          Sound.play_cursor if @page != last_page
        end

        def process_handling
          return unless open? && active
          process_jump if Input.trigger?(:A)
          process_back if Input.repeat?(:B)
          process_ok if Input.trigger?(:C)
        end

        def process_jump
          if @index != 89
            @index = 89
            Sound.play_cursor
          end
        end

        def process_back
          Sound.play_cancel if @edit_window.back
        end

        def process_ok
          if !character.empty?
            if @edit_window.add(character)
              Sound.play_ok
            else
              Sound.play_buzzer
            end
          elsif is_page_change?
            Sound.play_ok
            cursor_pagedown
          elsif is_ok?
            if @edit_window.name.empty?
              if @edit_window.restore_default
                Sound.play_ok
              else
                Sound.play_buzzer
              end
            else
              Sound.play_ok
              call_ok_handler
            end
          end
        end
      end

      Scene_Name.class_eval do
        def start
          super
          @actor = $game_actors[@actor_id]
          @edit_window = Window_NameEdit.new(@actor, @max_char)
          @input_window = BsPort.input_window_class.new(@edit_window)
          @input_window.set_handler(:ok, method(:on_input_ok))
        end

        def update
          super
        end

        def on_input_ok
          @actor.name = @edit_window.name
          BsPort.unlock("name_chosen")
          return_scene
        end
      end
    end
  rescue StandardError
  end

  def self.check_progress
    return unless defined?(SceneManager) && SceneManager.scene
    in_map = defined?(Scene_Map) && SceneManager.scene_is?(Scene_Map)
    in_battle = defined?(Scene_Battle) && SceneManager.scene_is?(Scene_Battle)
    return unless in_map || in_battle
    return unless defined?($game_party) && $game_party && defined?($game_system) && $game_system
    return unless defined?($game_map) && $game_map && $game_map.map_id > 0

    if in_battle
      @was_in_battle = true
    elsif @was_in_battle && in_map
      @was_in_battle = false
      unlock("first_victory")
    end

    steps = ($game_party.steps rescue 0)
    saves = ($game_system.save_count rescue 0)
    battles = ($game_system.battle_count rescue 0)

    # Не триггерим ачивки на стартовом интро, пока игрок реально не начал играть
    return if steps < 1 && saves < 1 && battles < 1

    unlock("first_step") if steps >= 1

    @maps_visited[$game_map.map_id] = true
    mc = @maps_visited.size
    unlock("deep_explore") if mc >= 10
    unlock("world_walker") if mc >= 25
    unlock("cartographer") if mc >= 50

    gold = ($game_party.gold rescue 0)
    unlock("souls_1000")   if gold >= 1000
    unlock("souls_10000")  if gold >= 10000
    unlock("souls_50000")  if gold >= 50000
    unlock("souls_100000") if gold >= 100000

    unlock("steps_100")   if steps >= 100
    unlock("steps_1000")  if steps >= 1000
    unlock("steps_5000")  if steps >= 5000
    unlock("steps_15000") if steps >= 15000

    unlock("first_save") if saves >= 1
    unlock("saves_5")    if saves >= 5
    unlock("saves_25")   if saves >= 25
    unlock("saves_50")   if saves >= 50

    unlock("first_battle")  if battles >= 1
    unlock("battles_10")    if battles >= 10
    unlock("battles_50")    if battles >= 50
    unlock("battles_150")   if battles >= 150
    unlock("battles_300")   if battles >= 300

    secs = (Graphics.frame_count / [Graphics.frame_rate, 1].max rescue 0)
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
      lvl = (leader.level rescue 1)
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

  def self.apply_aspect
    wide = File.exist?(WIDE_FILE) ? (File.read(WIDE_FILE).strip != "0") : true
    return if @last_wide == wide
    @last_wide = wide
    Graphics.fixed_aspect_ratio = !wide if Graphics.respond_to?(:fixed_aspect_ratio=)
  rescue StandardError
  end

  def self.update_fps
    @fps_frames += 1
    now = Time.now
    dt = now - @fps_last
    if dt >= 1.0
      fps = (@fps_frames / dt).round
      File.write(FPS_FILE, fps.to_s) rescue nil
      @fps_frames = 0
      @fps_last = now
    end
  rescue StandardError
  end

  def self.tick
    update_fps
    install_hooks if !@hooked && defined?(Window_NameInput)
    @tick += 1
    apply_aspect if (@tick % 30) == 1
    check_progress if (@tick % 60) == 1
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

# Фикс квадратиков (□) — замена всех неподдерживаемых шрифтом символов на базовый ASCII
module BsPort
  UNKNOWN_LOG = File.join(File.dirname(__FILE__), "bs_unknown_chars.txt")
  @logged_chars = {}

  def self.clean_text(s)
    return s unless s.is_a?(String)
    return s if s.ascii_only?
    out = s.dup
    out.gsub!(/[【〔［]/, "[")
    out.gsub!(/[】〕］]/, "]")
    out.gsub!(/[《≪〈]/, "<")
    out.gsub!(/[》≫〉]/, ">")
    out.gsub!(/[「『«]/, """)
    out.gsub!(/[」』»]/, """)
    out.gsub!(/[×✕✖╳]/, "x")
    out.gsub!(/[個本枚冊回体]/, "")
    out.gsub!(/[　 ]/, " ")
    out.gsub!(/[・•·]/, "-")
    out.gsub!(/[～〜]/, "~")
    out.gsub!(/[：]/, ":")
    out.gsub!(/[！]/, "!")
    out.gsub!(/[？]/, "?")
    out.gsub!(/[（]/, "(")
    out.gsub!(/[）]/, ")")
    out.gsub!(/[＋]/, "+")
    out.gsub!(/[－—―–]/, "-")
    out.gsub!(/[…]/, "...")
    out.gsub!(/[№]/, "#")
    out.gsub!(/[♪♥♡★☆◆◇■□●○▲▼※]/, "*")
    out.gsub!(/[→⇒]/, "->")
    out.gsub!(/[←⇐]/, "<-")
    # Логируем и убираем любые оставшиеся иероглифы/спецсимволы (не ASCII и не кириллица)
    out.gsub!(/[^\x00-\x7F\u0400-\u04FF]/) do |ch|
      code = ch.ord
      unless @logged_chars[code]
        @logged_chars[code] = true
        File.open(UNKNOWN_LOG, "a") { |f| f.puts(format("U+%04X %s", code, ch)) } rescue nil
      end
      ""
    end
    out
  end
end

class Bitmap
  alias_method :__bs_draw_text, :draw_text unless method_defined?(:__bs_draw_text)
  alias_method :__bs_text_size, :text_size unless method_defined?(:__bs_text_size)

  def draw_text(*args)
    idx = args[0].is_a?(Rect) ? 1 : 4
    args[idx] = BsPort.clean_text(args[idx]) if args[idx].is_a?(String)
    __bs_draw_text(*args)
  end

  def text_size(str)
    __bs_text_size(BsPort.clean_text(str))
  end
end
