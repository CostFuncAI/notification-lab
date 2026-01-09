# Notification Lab - Analytics Event Specification

**Status:** FINAL
**Version:** 1.0

## Overview

Analytics for Notification Lab to understand usage patterns. Since this is a developer tool, analytics are minimal and focused on feature usage.

**Note:** Analytics are optional for this developer tool. Implementation can use simple local logging or no analytics at all.

## Events

### NL-001: app_opened
**Description:** App launched

**Properties:**
| Property | Type | Required | Description |
|----------|------|----------|-------------|
| launch_count | Integer | Yes | Total times app has been opened |

---

### NL-002: notification_sent
**Description:** User successfully sent a notification

**Properties:**
| Property | Type | Required | Description |
|----------|------|----------|-------------|
| source_app | String | Yes | Package name used (or "self") |
| style | String | Yes | Style: default, bigtext, bigpicture, inbox, media, messaging |
| has_actions | Boolean | Yes | Whether actions were configured |
| action_count | Integer | No | Number of actions (0-3) |
| has_reply | Boolean | Yes | Whether inline reply enabled |
| send_type | String | Yes | immediate, delayed, multiple |
| from_template | Boolean | Yes | Whether from a template |
| template_id | String | No | Template ID if applicable |

---

### NL-003: notification_send_failed
**Description:** Notification failed to send

**Properties:**
| Property | Type | Required | Description |
|----------|------|----------|-------------|
| error_type | String | Yes | Error category |
| error_message | String | No | Error details |

---

### NL-004: template_used
**Description:** User loaded a template

**Properties:**
| Property | Type | Required | Description |
|----------|------|----------|-------------|
| template_id | String | Yes | Template identifier |
| template_category | String | Yes | Category name |
| is_builtin | Boolean | Yes | Built-in vs user template |
| action | String | Yes | load, send_now, duplicate |

---

### NL-005: template_saved
**Description:** User saved a new template

**Properties:**
| Property | Type | Required | Description |
|----------|------|----------|-------------|
| template_name | String | Yes | User-provided name |
| style | String | Yes | Notification style used |
| has_actions | Boolean | Yes | Whether has actions |

---

### NL-006: history_action
**Description:** User interacted with history

**Properties:**
| Property | Type | Required | Description |
|----------|------|----------|-------------|
| action | String | Yes | resend, edit_resend, delete, clear_all |
| entry_age_hours | Integer | No | How old the entry was |

---

### NL-007: section_expanded
**Description:** User expanded a composer section

**Properties:**
| Property | Type | Required | Description |
|----------|------|----------|-------------|
| section | String | Yes | rich_content, actions, conversation, advanced |

---

### NL-008: tab_changed
**Description:** User switched tabs

**Properties:**
| Property | Type | Required | Description |
|----------|------|----------|-------------|
| from_tab | String | Yes | Previous tab |
| to_tab | String | Yes | New tab |

## Implementation Notes

- All events are optional - app functions without analytics
- Can use simple logcat logging during development
- No PII should be collected
- Events help understand which features are most used
