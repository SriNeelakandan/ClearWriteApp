use harper_core::linting::{LintGroup, Linter, Suggestion};
use harper_core::parsers::PlainEnglish;
use harper_core::spell::FstDictionary;
use harper_core::{Dialect, Document};
use jni::{JNIEnv, objects::{JClass, JString}, sys::jstring};
use serde_json::json;

fn run(text: &str, dialect: &str) -> String {
    let dialect = match dialect {
        "American" => Dialect::American,
        "British" => Dialect::British,
        _ => Dialect::Indian,
    };
    let doc = Document::new_curated(text, &PlainEnglish);
    let mut linter = LintGroup::new_curated(FstDictionary::curated(), dialect);
    // Harper counts chars; Kotlin strings count UTF-16 units.
    let mut at = vec![0usize];
    for c in text.chars() {
        at.push(at[at.len() - 1] + c.len_utf16());
    }
    let out: Vec<_> = linter.lint(&doc).into_iter().map(|l| {
        let (op, t): (&str, Option<String>) = match l.suggestions.first() {
            Some(Suggestion::ReplaceWith(c)) => ("replace", Some(c.iter().collect())),
            Some(Suggestion::InsertAfter(c)) => ("after", Some(c.iter().collect())),
            Some(Suggestion::Remove) => ("remove", None),
            None => ("none", None),
        };
        json!({"start": at[l.span.start], "end": at[l.span.end], "op": op, "text": t,
               "message": l.message, "kind": format!("{:?}", l.lint_kind)})
    }).collect();
    serde_json::Value::Array(out).to_string()
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_app_clearwrite_Engine_lint(
    mut env: JNIEnv, _c: JClass, text: JString, dialect: JString) -> jstring {
    let text: String = env.get_string(&text).map(Into::into).unwrap_or_default();
    let dialect: String = env.get_string(&dialect).map(Into::into).unwrap_or_default();
    let out = std::panic::catch_unwind(|| run(&text, &dialect)).unwrap_or_else(|_| "[]".into());
    env.new_string(out).map(|s| s.into_raw()).unwrap_or(std::ptr::null_mut())
}
