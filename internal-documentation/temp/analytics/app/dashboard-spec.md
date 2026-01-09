# Notification Lab - Dashboard Specification

**Status:** FINAL
**Version:** 1.0

## Overview

Since Notification Lab is a developer tool, dashboards are optional. This spec provides guidance if analytics are implemented.

## Dashboard: Usage Overview

### Key Metrics
- Total notifications sent (lifetime)
- Notifications sent today
- Most used notification styles
- Most used source apps (for spoofing)
- Template usage rate

### Charts
1. **Notifications by Style** - Pie chart showing distribution
2. **Daily Send Volume** - Line chart over past 30 days
3. **Top Templates** - Bar chart of most-used templates

## Dashboard: Feature Adoption

### Metrics
- % using advanced features (actions, messaging style)
- % using templates vs custom
- % using delayed/multiple send
- User template creation rate

## Implementation

Analytics dashboards are **optional** for this developer tool. Local logging to logcat is sufficient for debugging purposes.

If implementing:
- Use Firebase Analytics or similar
- Keep events minimal
- Focus on feature usage, not user tracking
