#!/usr/bin/env bash
# Shared shell code of the measurement scripts; source it, do not run it.
#
# The superseded-run rule: recorded data is never deleted. When a measurement produces a run file whose name differs
# from the committed one, the committed file is moved to a directory the caller names with --superseded-to; without
# that directory the helper refuses and changes nothing. A new run with the same name as the committed file changes
# nothing: the data is deterministic and the file already is the recorded one.
#
#   supersede_check   <superseded dir or empty> <data dir> <file name prefix> <new run file> [<kept name>...]
#       Returns 1 with a message naming the option when a previous run file of a different name is present and the
#       directory is empty. Changes nothing.
#   supersede_install <superseded dir or empty> <data dir> <file name prefix> <new run file> [<kept name>...]
#       Runs the check; then moves every previous run file of a different name into the directory (mkdir -p, git mv
#       when the file is tracked, else mv), prints one line per file moved, and copies the new run file into the data
#       directory unless a file of that name is already there.
#
# A previous run file is <data dir>/<prefix>*.json. Each optional <kept name> is the bare name of a file that is left in
# place, neither moved nor counted as superseded (a frozen results page links to it).

supersede_previous() {
  local data_dir="$1" prefix="$2" new_name="$3" file kept skip
  shift 3
  for file in "$data_dir"/"$prefix"*.json; do
    [ -e "$file" ] || continue
    [ "$(basename "$file")" = "$new_name" ] && continue
    skip=0
    for kept in "$@"; do
      [ "$(basename "$file")" = "$kept" ] && skip=1
    done
    [ "$skip" = 0 ] || continue
    printf '%s\n' "$file"
  done
}

supersede_check() {
  local superseded_dir="$1" data_dir="$2" prefix="$3" new_file="$4" previous
  shift 4
  previous=$(supersede_previous "$data_dir" "$prefix" "$(basename "$new_file")" "$@")
  if [ -n "$previous" ] && [ -z "$superseded_dir" ]; then
    {
      echo "the recorded run file $(basename "${previous%%$'\n'*}") is superseded by $(basename "$new_file")"
      echo "and is never deleted; pass --superseded-to <directory> to say where it goes."
      echo "Nothing was changed; the new run is kept at $new_file"
    } >&2
    return 1
  fi
}

supersede_install() {
  local superseded_dir="$1" data_dir="$2" prefix="$3" new_file="$4" previous file target
  shift 4
  supersede_check "$superseded_dir" "$data_dir" "$prefix" "$new_file" "$@" || return 1
  previous=$(supersede_previous "$data_dir" "$prefix" "$(basename "$new_file")" "$@")
  if [ -n "$previous" ]; then
    mkdir -p "$superseded_dir"
    superseded_dir=$(cd "$superseded_dir" && pwd)
    while IFS= read -r file; do
      target="$superseded_dir/$(basename "$file")"
      if git -C "$data_dir" ls-files --error-unmatch -- "$(basename "$file")" >/dev/null 2>&1; then
        git -C "$data_dir" mv -- "$(basename "$file")" "$target"
      else
        mv -- "$file" "$target"
      fi
      echo "superseded: moved $file to $target"
    done <<< "$previous"
  fi
  [ -e "$data_dir/$(basename "$new_file")" ] || cp -- "$new_file" "$data_dir/$(basename "$new_file")"
}
