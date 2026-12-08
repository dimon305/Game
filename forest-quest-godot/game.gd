extends Node2D

const TILE := 32
const MAP_W := 64
const MAP_H := 48
const SAVE_PATH := "user://valley_save.cfg"

var player := Vector2(960.0, 800.0)
var speed := 190.0
var day := 1
var minutes := 420
var energy := 100
var health := 100
var coins := 35
var seeds := 8
var turnips := 0
var wood := 0
var stone := 0
var selected_tool := 0
var tilled: Dictionary = {}
var watered: Dictionary = {}
var crops: Dictionary = {}
var message_time := 5.0
var time_accumulator := 0.0
@onready var camera: Camera2D = $Camera2D
var quest_stage := 0
var move_vector := Vector2.ZERO
var ui: CanvasLayer
var status_label: Label
var message_label: Label
var inventory_label: Label
var clock_label: Label

const TOOL_NAMES := ["Рука", "Мотыга", "Лейка", "Топор", "Кирка"]

func _ready() -> void:
	load_game()
	camera.make_current()
	camera.position = player
	make_ui()
	queue_redraw()

func _process(delta: float) -> void:
	var direction := Input.get_vector("ui_left", "ui_right", "ui_up", "ui_down")
	if move_vector != Vector2.ZERO:
		direction = move_vector
	if direction.length() > 0.05:
		var step := direction.normalized() * speed * delta
		var candidate := player + step
		if not blocked(candidate):
			player = candidate
		time_accumulator += delta * 12.0
		while time_accumulator >= 1.0:
			minutes = mini(1140, minutes + 1)
			time_accumulator -= 1.0
		queue_redraw()
	camera.position = player
	if message_time > 0.0:
		message_time -= delta
		if message_time <= 0.0:
			message_label.text = ""
	update_hud()

func blocked(p: Vector2) -> bool:
	if p.x < 64 or p.y < 64 or p.x > MAP_W * TILE - 64 or p.y > MAP_H * TILE - 64:
		return true
	if p.x > 1240 and p.x < 1430 and p.y > 320 and p.y < 1120:
		return true
	if Rect2(520, 440, 220, 160).has_point(p) or Rect2(820, 420, 150, 130).has_point(p):
		return true
	return false

func _draw() -> void:
	var view := get_viewport_rect().size
	var left := int((player.x - view.x * 0.65) / TILE) - 2
	var top := int((player.y - view.y * 0.65) / TILE) - 2
	var right := left + int(view.x / TILE) + 8
	var bottom := top + int(view.y / TILE) + 8
	for y in range(maxi(0, top), mini(MAP_H, bottom)):
		for x in range(maxi(0, left), mini(MAP_W, right)):
			var cell := Vector2i(x, y)
			var pos := Vector2(x * TILE, y * TILE)
			var base := Color("#6f9c58")
			if (x * 7 + y * 13) % 9 == 0:
				base = Color("#78a660")
			if x < 5 or y < 4:
				base = Color("#527b4a")
			draw_rect(Rect2(pos, Vector2(TILE, TILE)), base)
			if (x + y) % 5 == 0:
				draw_rect(Rect2(pos + Vector2(8, 8), Vector2(3, 3)), Color("#9bbb70"))
			if cell in tilled:
				draw_rect(Rect2(pos + Vector2(2, 5), Vector2(28, 22)), Color("#765039"))
				for k in range(3):
					draw_line(pos + Vector2(4, 10 + k * 6), pos + Vector2(28, 10 + k * 6), Color("#9b704b"), 2)
			if cell in crops:
				var stage: int = int(crops[cell])
				var crop_color := Color("#5d9c3d") if stage < 3 else Color("#e5c34e")
				draw_rect(Rect2(pos + Vector2(12, 9), Vector2(8, 17)), Color("#3d7138"))
				draw_rect(Rect2(pos + Vector2(5, 8), Vector2(10, 7 + stage * 2)), crop_color)
				draw_rect(Rect2(pos + Vector2(17, 5), Vector2(10, 8 + stage * 2)), crop_color)
				if cell in watered:
					draw_rect(Rect2(pos + Vector2(2, 26), Vector2(28, 4)), Color("#4b8db5"))
	for x in range(13, 37):
		draw_rect(Rect2(x * TILE, 20 * TILE, TILE, TILE), Color("#b99a69"))
	draw_rect(Rect2(1248, 320, 192, 800), Color("#4e91b5"))
	for yy in range(340, 1100, 36):
		draw_line(Vector2(1260, yy), Vector2(1425, yy + 12), Color("#8bc5d6"), 3)
	draw_rect(Rect2(520, 440, 220, 160), Color("#d9c49a"))
	draw_rect(Rect2(500, 420, 260, 45), Color("#8b4e43"))
	draw_rect(Rect2(610, 520, 40, 80), Color("#67432f"))
	draw_rect(Rect2(545, 475, 42, 38), Color("#82b9c9"))
	draw_rect(Rect2(820, 420, 150, 130), Color("#d2b88a"))
	draw_rect(Rect2(800, 402, 190, 38), Color("#7d5140"))
	draw_rect(Rect2(880, 485, 30, 65), Color("#67432f"))
	for t in [Vector2(350,350), Vector2(420,700), Vector2(1080,330), Vector2(1540,500), Vector2(1700,900), Vector2(900,1250), Vector2(400,1300), Vector2(1800,300)]:
		draw_rect(Rect2(t + Vector2(12, 25), Vector2(10, 24)), Color("#765039"))
		draw_circle(t + Vector2(17, 17), 25, Color("#315f3c"))
		draw_circle(t + Vector2(4, 8), 15, Color("#427b48"))
	var p := player
	draw_rect(Rect2(p + Vector2(-9, -15), Vector2(18, 25)), Color("#315d9b"))
	draw_rect(Rect2(p + Vector2(-8, -27), Vector2(16, 13)), Color("#efbd8b"))
	draw_rect(Rect2(p + Vector2(-10, -31), Vector2(20, 7)), Color("#60412e"))
	draw_rect(Rect2(p + Vector2(-6, 5), Vector2(5, 11)), Color("#493a32"))
	draw_rect(Rect2(p + Vector2(2, 5), Vector2(5, 11)), Color("#493a32"))
	draw_rect(Rect2(760, 690, 18, 25), Color("#b85d83"))
	draw_rect(Rect2(763, 677, 13, 13), Color("#efc29b"))
	draw_rect(Rect2(760, 673, 18, 6), Color("#553c32"))

func make_ui() -> void:
	ui = CanvasLayer.new()
	add_child(ui)
	var root := Control.new()
	root.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	ui.add_child(root)
	var top := PanelContainer.new()
	top.position = Vector2(12, 12)
	top.size = Vector2(420, 76)
	root.add_child(top)
	var box := VBoxContainer.new()
	top.add_child(box)
	status_label = Label.new()
	status_label.add_theme_font_size_override("font_size", 17)
	box.add_child(status_label)
	clock_label = Label.new()
	clock_label.add_theme_font_size_override("font_size", 14)
	box.add_child(clock_label)
	var inv := PanelContainer.new()
	inv.position = Vector2(12, 96)
	inv.size = Vector2(420, 34)
	root.add_child(inv)
	inventory_label = Label.new()
	inventory_label.add_theme_font_size_override("font_size", 14)
	inv.add_child(inventory_label)
	message_label = Label.new()
	message_label.position = Vector2(250, 12)
	message_label.size = Vector2(460, 42)
	message_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	message_label.add_theme_font_size_override("font_size", 18)
	root.add_child(message_label)
	add_hold_button(root, "▲", Vector2(78, 340), "ui_up")
	add_hold_button(root, "◀", Vector2(18, 395), "ui_left")
	add_hold_button(root, "▼", Vector2(78, 450), "ui_down")
	add_hold_button(root, "▶", Vector2(138, 395), "ui_right")
	add_button(root, "Действие", Vector2(760, 430), Vector2(170, 64), do_action)
	add_button(root, "Инструмент", Vector2(760, 355), Vector2(170, 58), next_tool)
	add_button(root, "Рюкзак", Vector2(760, 280), Vector2(170, 58), show_inventory)
	add_button(root, "Сон", Vector2(760, 205), Vector2(170, 58), sleep_day)
	update_hud()

func add_button(root: Control, title: String, pos: Vector2, size: Vector2, callback: Callable) -> void:
	var b := Button.new()
	b.text = title
	b.position = pos
	b.size = size
	b.add_theme_font_size_override("font_size", 16)
	b.pressed.connect(callback)
	root.add_child(b)

func add_hold_button(root: Control, title: String, pos: Vector2, action: String) -> void:
	var b := Button.new()
	b.text = title
	b.position = pos
	b.size = Vector2(58, 58)
	b.add_theme_font_size_override("font_size", 22)
	b.button_down.connect(func(): Input.action_press(action))
	b.button_up.connect(func(): Input.action_release(action))
	root.add_child(b)

func update_hud() -> void:
	if not is_instance_valid(status_label):
		return
	status_label.text = "День %d   Монеты: %d   Энергия: %d   Здоровье: %d   %s" % [day, coins, energy, health, TOOL_NAMES[selected_tool]]
	clock_label.text = "Время: %02d:%02d" % [int(minutes / 60), minutes % 60]
	inventory_label.text = "Семена: %d   Репа: %d   Дерево: %d   Камень: %d" % [seeds, turnips, wood, stone]

func say(text: String, duration := 3.0) -> void:
	message_time = duration
	message_label.text = text

func next_tool() -> void:
	selected_tool = (selected_tool + 1) % TOOL_NAMES.size()
	say("Инструмент: " + TOOL_NAMES[selected_tool], 2.0)

func near_cell() -> Vector2i:
	return Vector2i(floori(player.x / TILE), floori(player.y / TILE))

func do_action() -> void:
	var target := near_cell() + Vector2i(0, 1)
	if player.distance_to(Vector2(770, 690)) < 90 and quest_stage == 0:
		quest_stage = 1
		say("Мара: Привет! Возьми мотыгу, вспаши землю и посади семена. Я покажу, что делать.")
		return
	if selected_tool == 1:
		if energy < 5:
			say("Мало энергии. Поспи, чтобы восстановиться.")
			return
		tilled[target] = true
		energy -= 5
		say("Земля вспахана. Переключись на руку и посади семена.")
	elif selected_tool == 2:
		if target in crops:
			watered[target] = true
			energy = maxi(0, energy - 2)
			say("Посев полит. Урожай растёт каждый новый день.")
		else:
			say("Здесь пока нечего поливать.")
	elif selected_tool == 3:
		wood += 1
		energy = maxi(0, energy - 4)
		say("Ты собрал древесину.")
	elif selected_tool == 4:
		stone += 1
		energy = maxi(0, energy - 4)
		say("Ты добыл камень.")
	else:
		if target in crops and int(crops[target]) >= 3:
			crops.erase(target)
			watered.erase(target)
			turnips += 1
			coins += 12
			say("Урожай собран! Репа продана за 12 монет.")
			if quest_stage == 2:
				quest_stage = 3
				say("Задание выполнено! Ты освоил основы фермерства.")
		elif target in tilled and not target in crops and seeds > 0:
			crops[target] = 0
			seeds -= 1
			say("Семена посажены. Не забудь полить их лейкой.")
			if quest_stage == 1:
				quest_stage = 2
		else:
			say("Подойди к грядке или поговори с Марой. Нужна мотыга, чтобы подготовить землю.")

func show_inventory() -> void:
	say("Рюкзак: семена %d, репа %d, дерево %d, камень %d. %s." % [seeds, turnips, wood, stone, TOOL_NAMES[selected_tool]], 4.0)

func sleep_day() -> void:
	day += 1
	minutes = 420
	energy = 100
	for key in crops.keys():
		if key in watered:
			crops[key] = mini(3, int(crops[key]) + 1)
	watered.clear()
	if day % 3 == 0:
		seeds += 2
	say("Наступил день %d. Энергия восстановлена. Проверь грядки!" % day, 4.0)
	save_game()
	queue_redraw()

func save_game() -> void:
	var cfg := ConfigFile.new()
	cfg.set_value("player", "position", player)
	cfg.set_value("player", "day", day)
	cfg.set_value("player", "minutes", minutes)
	cfg.set_value("player", "energy", energy)
	cfg.set_value("player", "health", health)
	cfg.set_value("player", "coins", coins)
	cfg.set_value("player", "seeds", seeds)
	cfg.set_value("player", "turnips", turnips)
	cfg.set_value("player", "wood", wood)
	cfg.set_value("player", "stone", stone)
	cfg.set_value("player", "quest_stage", quest_stage)
	cfg.set_value("farm", "tilled", tilled.keys())
	cfg.set_value("farm", "watered", watered.keys())
	var crop_data: Dictionary = {}
	for key in crops:
		crop_data[str(key.x) + "," + str(key.y)] = crops[key]
	cfg.set_value("farm", "crops", crop_data)
	cfg.save(SAVE_PATH)

func load_game() -> void:
	var cfg := ConfigFile.new()
	if cfg.load(SAVE_PATH) != OK:
		return
	player = cfg.get_value("player", "position", player)
	day = cfg.get_value("player", "day", day)
	minutes = cfg.get_value("player", "minutes", minutes)
	energy = cfg.get_value("player", "energy", energy)
	health = cfg.get_value("player", "health", health)
	coins = cfg.get_value("player", "coins", coins)
	seeds = cfg.get_value("player", "seeds", seeds)
	turnips = cfg.get_value("player", "turnips", turnips)
	wood = cfg.get_value("player", "wood", wood)
	stone = cfg.get_value("player", "stone", stone)
	quest_stage = cfg.get_value("player", "quest_stage", quest_stage)
	for key in cfg.get_value("farm", "tilled", []):
		tilled[key] = true
	for key in cfg.get_value("farm", "watered", []):
		watered[key] = true
	var crop_data: Dictionary = cfg.get_value("farm", "crops", {})
	for raw_key in crop_data:
		var parts := str(raw_key).split(",")
		if parts.size() == 2:
			crops[Vector2i(int(parts[0]), int(parts[1]))] = int(crop_data[raw_key])
