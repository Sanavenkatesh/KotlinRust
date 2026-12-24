use jni::objects::JObject;
use jni::sys::jdouble;
use jni::EnvUnowned;

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_sanavenkat_kotlinrust_NativeCalculator_add(
    _env: EnvUnowned,
    _this: JObject,
    a: jdouble,
    b: jdouble,
) -> jdouble {
    a + b
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_sanavenkat_kotlinrust_NativeCalculator_subtract(
    _env: EnvUnowned,
    _this: JObject,
    a: jdouble,
    b: jdouble,
) -> jdouble {
    a - b
}