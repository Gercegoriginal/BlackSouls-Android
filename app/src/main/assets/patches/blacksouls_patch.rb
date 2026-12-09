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

  BOSS_RULES = {
    "HIRYUHERU"     => ["hellkaiser", "хелкайзер", "виверн", "wyvern", "飛竜"],
    "HADAKA"        => ["naked king", "голый король", "обнажённ", "裸の王"],
    "BUMEREN"       => ["bremen", "бремен", "ブレーメン"],
    "HIENA"         => ["hyena", "гиен", "ハイエナ"],
    "HAMERUN"       => ["hamelin", "гамельн", "крысолов", "ハーメルン"],
    "YROIKISHI"     => ["armor knight", "рыцарь в доспех", "бронированн", "鎧騎士"],
    "PATORASH"      => ["patrasche", "патраш", "パトラッシュ"],
    "HENZERU"       => ["hansel", "гензель", "гретель", "gretel", "ヘンゼル"],
    "KURAKEN"       => ["kraken", "кракен", "クラーケン"],
    "AHIRU"         => ["ugly duckling", "гадкий утён", "утенок", "アヒル"],
    "BEHIMOS"       => ["behemoth", "бегемот", "ベヒーモス"],
    "MAMENOKI"      => ["beanstalk", "бобов", "豆の木"],
    "KANSHISHA"     => ["watcher", "наблюдател", "страж", "監視者"],
    "PETERNPAN"     => ["peter pan", "питер пэн", "ピーターパン"],
    "UTAUHONE"      => ["singing bone", "поющая кость", "歌う骨"],
    "FURYU"         => ["ancient dragon", "древний дракон", "古竜"],
    "KAERU"         => ["frog", "лягуш", "カエル"],
    "ARAJIN"        => ["aladdin", "аладдин", "アラジン"],
    "ADAMU"         => ["adam", "адам", "アダム"],
    "SHINDERERA"    => ["cinderella", "золушк", "シンデレラ"],
    "TAIYOUNOKISHI" => ["sun knight", "рыцарь солнц", "солнечн", "太陽の騎士"],
    "MAKINOBASHA"   => ["carriage", "карет", "馬車"],
    "NINGYO"        => ["mermaid", "русал", "人魚"],
    "SHIKIJOU"      => ["lust", "похот", "色情"],
    "SHIRAYUKI"     => ["snow white", "белоснеж", "白雪"],
    "RAPUN"         => ["rapunzel", "рапунцел", "ラプンツェル"],
    "DEMON"         => ["demon", "демон", "デーモン"],
    "HANCE"         => ["hance", "ганс", "ハンス"],
    "TOKEIWANI"     => ["crocodile", "крокодил", "時計ワニ"],
    "ROBANOOU"      => ["donkey", "ослин", "осёл", "ロバの王"],
    "HELKAISER"     => ["helkaiser", "хелкайзер", "ヘルカイザー"],
    "SHINDOBATO"    => ["sinbad", "синдбад", "シンドバッド"],
    "KOKURYU"       => ["black dragon", "чёрный дракон", "черный дракон", "黒竜"],
    "RIRITH"        => ["lilith", "лилит", "リリス"],
    "BANDA"         => ["bandersnatch", "брандашмыг", "バンダースナッチ"],
    "SHIRASU"       => ["shirasu", "сирас", "シラス"],
    "VIRUTO"        => ["wilt", "вилт", "вильто", "ヴィルト"],
    "VAMPARE"       => ["vampire", "вампир", "ヴァンパイア"],
    "KUROKISHI"     => ["black knight", "чёрный рыцарь", "черный рыцарь", "黒騎士"],
    "BAFO"          => ["baphomet", "бафомет", "バフォメット"],
    "VICTORIA"      => ["victoria", "виктория", "ヴィクトリア"],
    "GOUMONJOOU"    => ["torture queen", "королева пыток", "拷問女王"],
    "AKAZUKIN"      => ["red hood", "красная шапочк", "赤ずきん"],
    "JABA"          => ["jabberwock", "бармаглот", "ジャバウォック"],
    "NOROWASHIANI"  => ["cursed brother", "проклятый брат", "呪わしい兄"],
    "NOROWASHIIMO"  => ["cursed sister", "проклятая сестр", "呪わしい妹"],
    "GOOSE"         => ["goose", "гусын", "матушка гус", "グース"],
    "MATCHIURI"     => ["match girl", "со спичками", "マッチ売"],
    "SEIJUJANNU"    => ["jeanne", "жанна", "ジャンヌ"],
    "SEIJOKATARINA" => ["katarina", "катарина", "каталина", "カタリナ"]
  }

  END_RULES = {
    "A_END"           => ["end a", "ending a", "концовка a", "a_end"],
    "B_END"           => ["end b", "ending b", "концовка b", "b_end"],
    "C_END"           => ["end c", "ending c", "концовка c", "c_end"],
    "D_END"           => ["end d", "ending d", "концовка d", "d_end"],
    "REDHOOD_END"     => ["redhood_end", "красная шапочка", "red hood end"],
    "LEAF_END"        => ["leaf_end", "лиф", "leaf end"],
    "DOROSH_END"      => ["dorosh_end", "дороти", "dorothy end"],
    "JANU_END"        => ["janu_end", "жанна", "jeanne end"],
    "VIKUTORIA_END"   => ["vikutoria_end", "виктория", "victoria end"],
    "MIRANDA_END"     => ["miranda_end", "миранда", "miranda end"],
    "KATARINA_END"    => ["katarina_end", "катарина", "katarina end"],
    "GESU_END"        => ["gesu_end", "гесу", "gesu end"],
    "ERUMA_END"       => ["eruma_end", "эльма", "elma end"],
    "ERIZABEDO_END"   => ["erizabedo_end", "елизавета", "elizabeth end"],
    "ITENDEDTHESTORY" => ["endedthestory", "itendedthestory", "история окончена"]
  }

  def self.match_and_unlock(text, rules)
    return if !text || text.empty?
    low = text.downcase
    rules.each do |ach_id, keys|
      next if @unlocked[ach_id]
      if keys.any? { |k| low.include?(k) }
        unlock(ach_id)
      end
    end
  end

  def self.check_progress
    return unless defined?(SceneManager) && SceneManager.scene
    in_map = defined?(Scene_Map) && SceneManager.scene_is?(Scene_Map)
    in_battle = defined?(Scene_Battle) && SceneManager.scene_is?(Scene_Battle)

    if in_battle && defined?($game_troop) && $game_troop
      @last_enemies = ($game_troop.members.map { |m| m.original_name.to_s } rescue [])
      @was_in_battle = true
    elsif @was_in_battle && in_map
      @was_in_battle = false
      if @last_enemies
        @last_enemies.each { |en_name| match_and_unlock(en_name, BOSS_RULES) }
      end
    end

    # Проверка имён активных переключателей на концовки
    if defined?($game_switches) && $game_switches && defined?($data_system) && $data_system && $data_system.switches
      sw_names = $data_system.switches
      (1...sw_names.size).each do |i|
        next unless $game_switches[i]
        nm = sw_names[i]
        next if !nm || nm.empty?
        match_and_unlock(nm, END_RULES)
      end
    end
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
