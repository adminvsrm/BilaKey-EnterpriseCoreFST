# Audit Notes

## Hard boundaries

- `engine/*` không được chạm `InputConnection`.
- `keyboard/*` không được tự commit text.
- `BilaKeyCommitController` là cổng duy nhất thay đổi text trong app đích.
- `CvnssOneWayConverter` chỉ chạy một chiều CVNSS/CVSS -> Unicode.

## Fixed v1.1.8 defect

Sai cũ:

```java
setComposingText(convert(rawBuffer), 1)
```

Đúng mới:

```java
setComposingText(rawBuffer, 1)
suggestionStrip.show(convert(rawBuffer))
```
