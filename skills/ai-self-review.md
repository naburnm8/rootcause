---
name: ai-self-review
description: Conduct an ai self-review of code changes
---


# AI self-review

Use this when you are prompted to conduct an AI self-review, or it is implied by the task at hand.

## Review

Create a subagent to search current local changes for possible errors and bugs. It must classify them into [IMPORTANT] and [MINOR] categories.

Proof the [IMPORTANT] bugs by launching two more subagents. If they do find the bug to be [IMPORTANT] then it stays.

AI self-review fails and requests changes if there are any [IMPORTANT] bugs. If there are only [MINOR] bugs then the review passes, but you must ask the user whether they must be fixed.