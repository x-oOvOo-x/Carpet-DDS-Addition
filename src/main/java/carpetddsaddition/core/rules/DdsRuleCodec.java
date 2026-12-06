/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 */
package carpetddsaddition.core.rules;

/**
 * Converts the stable external Carpet string representation to a typed DDS value.
 * 在 Carpet 字符串格式与类型化规则值之间转换。
 */
public interface DdsRuleCodec<T> {
    T parse(String value);
    String serialize(T value);
}
