#include "sakura/bedrock/Runtime.h"

#include <cctype>
#include <iomanip>
#include <limits>
#include <sstream>
#include <stdexcept>

namespace sakura::bedrock {

Vec3 Vec3::add(double dx, double dy, double dz) const {
    return {x + dx, y + dy, z + dz};
}

Vec3 Vec3::subtract(const Vec3& other) const {
    return {x - other.x, y - other.y, z - other.z};
}

double Vec3::distance(const Vec3& other) const {
    const auto delta = subtract(other);
    return std::sqrt(delta.x * delta.x + delta.y * delta.y + delta.z * delta.z);
}

double Vec3::horizontal_distance(const Vec3& other) const {
    return std::hypot(x - other.x, z - other.z);
}

float Vec3::yaw_to(const Vec3& other) const {
    return static_cast<float>(std::atan2(other.z - z, other.x - x) * 180.0 / std::acos(-1.0)) - 90.0F;
}

float Vec3::pitch_to(const Vec3& other) const {
    const double flat = std::hypot(other.x - x, other.z - z);
    return static_cast<float>(-std::atan2(other.y - y, flat) * 180.0 / std::acos(-1.0));
}

float Rotation::wrap_degrees(float angle) {
    float wrapped = std::fmod(angle, 360.0F);
    if (wrapped >= 180.0F) wrapped -= 360.0F;
    if (wrapped < -180.0F) wrapped += 360.0F;
    return wrapped;
}

Rotation Rotation::wrapped() const {
    return {wrap_degrees(yaw), std::clamp(pitch, -90.0F, 90.0F)};
}

float Rotation::angle_to(const Rotation& other) const {
    const auto direction = [](Rotation r) {
        const double yaw_rad = r.yaw * std::acos(-1.0) / 180.0;
        const double pitch_rad = r.pitch * std::acos(-1.0) / 180.0;
        const double cos_pitch = std::cos(pitch_rad);
        return Vec3{-std::sin(yaw_rad) * cos_pitch, -std::sin(pitch_rad), std::cos(yaw_rad) * cos_pitch};
    };
    const auto a = direction(*this);
    const auto b = direction(other);
    const double dot = a.x * b.x + a.y * b.y + a.z * b.z;
    return static_cast<float>(std::acos(std::clamp(dot, -1.0, 1.0)) * 180.0 / std::acos(-1.0));
}

Vec3 EntityRef::center() const {
    return position.add(0, 0.9, 0);
}

Vec3 ClientBridge::eye_position() const {
    return position().add(0, 1.62, 0);
}

Module::Module(ModuleInfo info) : info_(info) {}

const ModuleInfo& Module::info() const { return info_; }
const std::vector<SettingInfo>& Module::settings() const { return settings_; }
bool Module::enabled() const { return enabled_; }

void Module::set_enabled(bool value, ClientBridge* bridge) {
    if (enabled_ == value) return;
    enabled_ = value;
    try {
        if (value) on_enable();
        else on_disable(bridge);
    } catch (...) {
        enabled_ = false;
        throw;
    }
}

std::string Module::status() const { return enabled_ ? "on" : "off"; }
void Module::tick(ModuleContext&) {}
void Module::render(ModuleContext&) {}
void Module::on_attack(ModuleContext&) {}
void Module::on_enable() {}
void Module::on_disable() {}
void Module::on_disable(ClientBridge*) { on_disable(); }

void Module::add_number(std::string name, std::string description, double initial,
                        double min, double max, double step, std::string unit) {
    if (step <= 0 || min > max) throw std::invalid_argument("invalid numeric setting range");
    const double bounded = std::clamp(initial, min, max);
    const double snapped = std::clamp(min + std::round((bounded - min) / step) * step, min, max);
    settings_.push_back({std::move(name), std::move(description), "number", snapped,
                         min, max, step, std::move(unit), {}});
}

void Module::add_boolean(std::string name, std::string description, bool initial) {
    settings_.push_back({std::move(name), std::move(description), "boolean", initial, 0, 0, 0, {}, {}});
}

void Module::add_mode(std::string name, std::string description, std::string initial,
                      std::vector<std::string> options) {
    if (options.empty() || std::find(options.begin(), options.end(), initial) == options.end()) {
        throw std::invalid_argument("mode default must be one of its options");
    }
    settings_.push_back({std::move(name), std::move(description), "mode", std::move(initial),
                         0, 0, 0, {}, std::move(options)});
}

SettingInfo& Module::setting(std::string_view name) {
    const auto it = std::find_if(settings_.begin(), settings_.end(),
        [name](const SettingInfo& s) { return s.name == name; });
    if (it == settings_.end()) throw std::out_of_range("unknown module setting");
    return *it;
}

const SettingInfo& Module::setting(std::string_view name) const {
    const auto it = std::find_if(settings_.begin(), settings_.end(),
        [name](const SettingInfo& s) { return s.name == name; });
    if (it == settings_.end()) throw std::out_of_range("unknown module setting");
    return *it;
}

double Module::number(std::string_view name) const { return std::get<double>(setting(name).value); }
bool Module::boolean(std::string_view name) const { return std::get<bool>(setting(name).value); }
const std::string& Module::mode(std::string_view name) const { return std::get<std::string>(setting(name).value); }

bool Module::mode_is(std::string_view name, std::string_view option) const {
    const auto& value = mode(name);
    return value.size() == option.size() &&
        std::equal(value.begin(), value.end(), option.begin(),
            [](char a, char b) { return std::tolower(static_cast<unsigned char>(a)) == std::tolower(static_cast<unsigned char>(b)); });
}

std::string Module::number_text(std::string_view name) const {
    std::ostringstream out;
    const auto& config = setting(name);
    if (config.step >= 1.0) {
        out << std::lround(number(name));
    } else {
        out << std::fixed << std::setprecision(3) << number(name);
    }
    return out.str();
}

int Module::number_int(std::string_view name) const {
    return static_cast<int>(std::lround(number(name)));
}

void Module::set_number(std::string_view name, double value) {
    auto& s = setting(name);
    if (s.type != "number") throw std::logic_error("setting is not numeric");
    const double bounded = std::clamp(value, s.min, s.max);
    s.value = std::clamp(s.min + std::round((bounded - s.min) / s.step) * s.step, s.min, s.max);
}

void Module::set_boolean(std::string_view name, bool value) {
    auto& s = setting(name);
    if (s.type != "boolean") throw std::logic_error("setting is not boolean");
    s.value = value;
}

void Module::set_mode(std::string_view name, std::string value) {
    auto& s = setting(name);
    if (s.type != "mode") throw std::logic_error("setting is not a mode");
    const auto it = std::find_if(s.options.begin(), s.options.end(), [&value](const std::string& option) {
        if (option.size() != value.size()) return false;
        return std::equal(option.begin(), option.end(), value.begin(), [](char a, char b) {
            return std::tolower(static_cast<unsigned char>(a)) == std::tolower(static_cast<unsigned char>(b));
        });
    });
    if (it == s.options.end()) throw std::invalid_argument("unknown mode option");
    s.value = *it;
}

std::optional<EntityRef> closest_target(const ClientBridge& bridge, double range) {
    std::optional<EntityRef> best;
    double best_distance = std::numeric_limits<double>::max();
    for (const auto& entity : bridge.entities(range)) {
        if (!entity.alive) continue;
        const double distance = entity.position.distance(bridge.position());
        if (distance < best_distance) {
            best_distance = distance;
            best = entity;
        }
    }
    return best;
}

Rotation rotation_to(const ClientBridge& bridge, const EntityRef& target) {
    const auto eye = bridge.eye_position();
    const auto point = target.center();
    return {eye.yaw_to(point), eye.pitch_to(point)};
}

double angle_to(const ClientBridge& bridge, const EntityRef& target) {
    return bridge.rotation().angle_to(rotation_to(bridge, target));
}

bool is_looking_at(const ClientBridge& bridge, const EntityRef& target, double slack) {
    return angle_to(bridge, target) <= std::max(0.25, slack);
}

bool elapsed(std::uint64_t now_ms, std::uint64_t last_ms, std::uint64_t delay_ms) {
    return now_ms >= last_ms && now_ms - last_ms >= delay_ms;
}

std::uint64_t interval_ms(double per_second) {
    return static_cast<std::uint64_t>(std::max(1.0, std::round(1000.0 / std::max(0.01, per_second))));
}

} // namespace sakura::bedrock
