#pragma once

#include <algorithm>
#include <cmath>
#include <cstdint>
#include <memory>
#include <optional>
#include <string>
#include <string_view>
#include <unordered_map>
#include <variant>
#include <vector>

namespace sakura::bedrock {

struct Vec3 {
    double x{};
    double y{};
    double z{};

    Vec3 add(double dx, double dy, double dz) const;
    Vec3 subtract(const Vec3& other) const;
    double distance(const Vec3& other) const;
    double horizontal_distance(const Vec3& other) const;
    float yaw_to(const Vec3& other) const;
    float pitch_to(const Vec3& other) const;
};

struct Rotation {
    float yaw{};
    float pitch{};

    Rotation wrapped() const;
    float angle_to(const Rotation& other) const;
    static float wrap_degrees(float angle);
};

struct EntityRef {
    int id{};
    std::string name;
    Vec3 position;
    Vec3 velocity;
    double health{};
    bool player{};
    bool alive{};

    Vec3 center() const;
};

struct ModuleInfo {
    std::string_view name;
    std::string_view category;
    std::string_view risk;
    std::string_view description;
    int key{};
};

struct SettingInfo {
    std::string name;
    std::string description;
    std::string type;
    std::variant<double, bool, std::string> value;
    double min{};
    double max{};
    double step{};
    std::string unit;
    std::vector<std::string> options;
};

class HudRenderer {
public:
    virtual ~HudRenderer() = default;
    virtual void text(std::string_view text, float x, float y, float scale, std::uint32_t color) = 0;
    virtual void box(const Vec3& min, const Vec3& max, std::uint32_t color) = 0;
};

class ClientBridge {
public:
    virtual ~ClientBridge() = default;

    virtual Vec3 position() const = 0;
    virtual Vec3 eye_position() const;
    virtual Rotation rotation() const = 0;
    virtual void set_rotation(Rotation rotation, bool silent) = 0;
    virtual Vec3 velocity() const = 0;
    virtual bool on_ground() const = 0;
    virtual bool sneaking() const = 0;
    virtual void set_sneaking(bool value) = 0;
    virtual bool sprinting() const = 0;
    virtual void set_sprinting(bool value) = 0;
    virtual bool moving() const = 0;
    virtual double reach() const = 0;
    virtual void set_reach(double blocks) = 0;
    virtual double health() const = 0;
    virtual void disconnect() = 0;
    virtual std::vector<EntityRef> entities(double radius) const = 0;
    virtual std::optional<EntityRef> crosshair(double max_distance) const = 0;
    virtual bool has_support(double forward_offset, double side_offset) const = 0;
    virtual bool line_of_sight(const Vec3& from, const EntityRef& target) const = 0;
    virtual int selected_slot() const = 0;
    virtual void select_slot(int slot) = 0;
    virtual int count(std::string_view item_id) const = 0;
    virtual int find_slot(std::string_view item_id) const = 0;
    virtual bool swap_offhand(std::string_view item_id) = 0;
    virtual void swing() = 0;
    virtual void attack(const EntityRef& target) = 0;
    virtual void use_item() = 0;
    virtual void jump() = 0;
    virtual void place_block(int x, int y, int z, int face) = 0;
    virtual void break_block(int x, int y, int z) = 0;
    virtual void send_chat(std::string_view message) = 0;
    virtual void send_packet(std::string_view channel, std::string_view payload) = 0;
    virtual void set_timer_multiplier(double multiplier) = 0;
    virtual void notify(std::string_view message) = 0;
    virtual HudRenderer& hud() = 0;
};

struct ModuleContext {
    ClientBridge& game;
    std::uint64_t now_ms;
};

class Module {
public:
    explicit Module(ModuleInfo info);
    virtual ~Module() = default;

    const ModuleInfo& info() const;
    const std::vector<SettingInfo>& settings() const;
    bool enabled() const;
    void set_enabled(bool value, ClientBridge* bridge = nullptr);
    virtual std::string status() const;
    virtual void tick(ModuleContext& context);
    virtual void render(ModuleContext& context);
    virtual void on_attack(ModuleContext& context);
    void set_number(std::string_view name, double value);
    void set_boolean(std::string_view name, bool value);
    void set_mode(std::string_view name, std::string value);

protected:
    void add_number(std::string name, std::string description, double initial,
                    double min, double max, double step, std::string unit = {});
    void add_boolean(std::string name, std::string description, bool initial);
    void add_mode(std::string name, std::string description, std::string initial,
                  std::vector<std::string> options);
    double number(std::string_view name) const;
    bool boolean(std::string_view name) const;
    const std::string& mode(std::string_view name) const;
    bool mode_is(std::string_view name, std::string_view option) const;
    std::string number_text(std::string_view name) const;
    int number_int(std::string_view name) const;
    virtual void on_enable();
    virtual void on_disable();
    virtual void on_disable(ClientBridge* bridge);

private:
    SettingInfo& setting(std::string_view name);
    const SettingInfo& setting(std::string_view name) const;

    ModuleInfo info_;
    std::vector<SettingInfo> settings_;
    bool enabled_{};
};

std::optional<EntityRef> closest_target(const ClientBridge& bridge, double range);
Rotation rotation_to(const ClientBridge& bridge, const EntityRef& target);
double angle_to(const ClientBridge& bridge, const EntityRef& target);
bool is_looking_at(const ClientBridge& bridge, const EntityRef& target, double slack);
bool elapsed(std::uint64_t now_ms, std::uint64_t last_ms, std::uint64_t interval_ms);
std::uint64_t interval_ms(double per_second);

} // namespace sakura::bedrock
