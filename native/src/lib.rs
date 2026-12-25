use jni::objects::{JObject, JString};
use jni::sys::jstring;
use jni::JNIEnv;

fn validate(name: &str, value: &str) -> &'static str {
    if name.len() < 6 || name.len() > 128 {
        return "INVALID_NAME";
    }

    let prefixes = [
        "DFFlag", "FFlag", "DFInt", "FInt", "DFFloat", "FFloat",
        "DFString", "FString", "DFLog", "FLog",
    ];
    let prefix = match prefixes.iter().find(|prefix| name.starts_with(**prefix)) {
        Some(prefix) => *prefix,
        None => return "INVALID_NAME",
    };

    let suffix = &name[prefix.len()..];
    if suffix.is_empty()
        || !suffix.chars().all(|c| c.is_ascii_alphanumeric() || c == '_')
    {
        return "INVALID_NAME";
    }

    let valid_value = match prefix {
        "DFFlag" | "FFlag" => value.eq_ignore_ascii_case("true") || value.eq_ignore_ascii_case("false"),
        "DFInt" | "FInt" => value.parse::<i64>().is_ok(),
        "DFFloat" | "FFloat" => value.parse::<f64>().map(|n| n.is_finite()).unwrap_or(false),
        "DFString" | "FString" | "DFLog" | "FLog" => value.len() <= 4096 && !value.contains('\0'),
        _ => false,
    };

    if valid_value { "VALID_UNKNOWN" } else { "INVALID_VALUE" }
}

#[no_mangle]
pub extern "system" fn Java_com_eouser_bloxium_NativeBridge_validateFlag(
    mut env: JNIEnv,
    _this: JObject,
    name: JString,
    value: JString,
) -> jstring {
    let name: String = match env.get_string(&name) {
        Ok(value) => value.into(),
        Err(_) => return std::ptr::null_mut(),
    };
    let value: String = match env.get_string(&value) {
        Ok(value) => value.into(),
        Err(_) => return std::ptr::null_mut(),
    };

    match env.new_string(validate(&name, &value)) {
        Ok(result) => result.into_raw(),
        Err(_) => std::ptr::null_mut(),
    }
}

#[cfg(test)]
mod tests {
    use super::validate;

    #[test]
    fn validates_flag_boolean() {
        assert_eq!(validate("FFlagExample", "true"), "VALID_UNKNOWN");
        assert_eq!(validate("FFlagExample", "yes"), "INVALID_VALUE");
    }

    #[test]
    fn validates_integer() {
        assert_eq!(validate("DFIntExample", "120"), "VALID_UNKNOWN");
        assert_eq!(validate("DFIntExample", "12.5"), "INVALID_VALUE");
    }

    #[test]
    fn rejects_invalid_names() {
        assert_eq!(validate("ExampleFlag", "true"), "INVALID_NAME");
        assert_eq!(validate("FFlag bad", "true"), "INVALID_NAME");
    }
}
