#!/usr/bin/env bash
# Downloads Termux git + openssh packages (and dependencies) for Android ABIs
# and stages them under shared/src/androidMain/assets/native-tools/<abi>/.
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ASSETS_ROOT="$ROOT_DIR/shared/src/androidMain/assets/native-tools"
TERMUX_REPO="https://packages.termux.dev/apt/termux-main"
ROOT_PACKAGES=(git openssh)

declare -A ANDROID_TOTERMUX=(
    [arm64-v8a]=aarch64
    [armeabi-v7a]=arm
    [x86_64]=x86_64
)

if [[ $# -gt 0 ]]; then
    ABIS=("$@")
else
    ABIS=(arm64-v8a armeabi-v7a x86_64)
fi

fetch_packages_index() {
    local arch="$1"
    local dest="$2"
    curl -fsSL "$TERMUX_REPO/dists/stable/main/binary-$arch/Packages.gz" -o "$dest"
}

package_field() {
    local file="$1"
    local package="$2"
    local field="$3"
    awk -v pkg="$package" -v fld="$field" '
        $1 == "Package:" && $2 == pkg { in_pkg = 1 }
        in_pkg && $1 == fld":" { sub(/^[^:]*:[[:space:]]*/, ""); print; exit }
        in_pkg && $1 == "Package:" && $2 != pkg { in_pkg = 0 }
    ' "$file"
}

resolve_dependencies() {
    local packages_file="$1"
    shift
    local -a queue=("$@")
    local -a resolved=()
    local -A seen=()

    while ((${#queue[@]} > 0)); do
        local pkg="${queue[0]}"
        queue=("${queue[@]:1}")
        [[ -n "${seen[$pkg]+x}" ]] && continue
        seen[$pkg]=1
        resolved+=("$pkg")

        local depends
        depends="$(package_field "$packages_file" "$pkg" "Depends" || true)"
        [[ -z "$depends" ]] && continue

        local dep
        IFS=',' read -ra dep_parts <<< "$depends"
        for dep in "${dep_parts[@]}"; do
            dep="$(echo "$dep" | sed -E 's/[|].*$//; s/ \([^)]*\)//g; s/^[[:space:]]+|[[:space:]]+$//g')"
            [[ -z "$dep" ]] && continue
            queue+=("$dep")
        done
    done

    printf '%s\n' "${resolved[@]}"
}

extract_deb_payload() {
    local deb="$1"
    local out_dir="$2"
    local tmp
    tmp="$(mktemp -d)"
    (
        cd "$tmp"
        ar x "$deb"
        local data_archive=""
        for candidate in data.tar.xz data.tar.gz data.tar.zst data.tar; do
            if [[ -f "$candidate" ]]; then
                data_archive="$candidate"
                break
            fi
        done
        [[ -n "$data_archive" ]] || exit 1
        tar -xf "$data_archive"
    )

    local prefix=""
    if [[ -d "$tmp/data/data/com.termux/files/usr" ]]; then
        prefix="$tmp/data/data/com.termux/files/usr"
    elif [[ -d "$tmp/usr" ]]; then
        prefix="$tmp/usr"
    else
        echo "Could not locate usr/ in $deb" >&2
        exit 1
    fi

    for subdir in bin lib libexec etc share; do
        if [[ -d "$prefix/$subdir" ]]; then
            mkdir -p "$out_dir/$subdir"
            cp -a "$prefix/$subdir/." "$out_dir/$subdir/"
        fi
    done

    rm -rf "$tmp"
}

resolve_symlinks_for_android_assets() {
    local root="$1"
    local scope
    for scope in bin libexec; do
        [[ -d "$root/$scope" ]] || continue
        local link
        while IFS= read -r -d '' link; do
            local target resolved
            target="$(readlink "$link")"
            if [[ "$target" == /* ]]; then
                resolved="$target"
            else
                resolved="$(cd "$(dirname "$link")" && realpath "$target" 2>/dev/null)" || continue
            fi
            [[ -e "$resolved" ]] || continue
            rm "$link"
            cp -a "$resolved" "$link"
            chmod +x "$link" 2>/dev/null || true
        done < <(find "$root/$scope" -type l -print0)
    done
}

prune_nonessential_files() {
    local root="$1"
    local bin_path name
    for bin_path in "$root/bin"/*; do
        [[ -e "$bin_path" ]] || continue
        name="$(basename "$bin_path")"
        case "$name" in
            git|git-*|ssh|ssh-*|scp|sftp) ;;
            *) rm -rf "$bin_path" ;;
        esac
    done
    rm -rf "$root/share"
    find "$root/lib" "$root/etc" -type l -delete 2>/dev/null || true
}

fetch_abi() {
    local android_abi="$1"
    local termux_arch="${ANDROID_TOTERMUX[$android_abi]:-}"
    if [[ -z "$termux_arch" ]]; then
        echo "Unsupported Android ABI: $android_abi" >&2
        exit 1
    fi

    local work_dir="$ASSETS_ROOT/.work/$android_abi"
    local out_dir="$ASSETS_ROOT/$android_abi"
    rm -rf "$work_dir" "$out_dir"
    mkdir -p "$work_dir/debs" "$out_dir"

    local packages_gz="$work_dir/Packages.gz"
    fetch_packages_index "$termux_arch" "$packages_gz"
    gunzip -c "$packages_gz" > "$work_dir/Packages"

    mapfile -t packages < <(resolve_dependencies "$work_dir/Packages" "${ROOT_PACKAGES[@]}")
    echo "[$android_abi] Fetching ${#packages[@]} Termux packages..."

    local pkg
    for pkg in "${packages[@]}"; do
        local filename
        filename="$(package_field "$work_dir/Packages" "$pkg" "Filename")"
        [[ -n "$filename" ]] || { echo "Missing Filename for $pkg" >&2; exit 1; }
        local deb_path="$work_dir/debs/$(basename "$filename")"
        if [[ ! -f "$deb_path" ]]; then
            curl -fsSL "$TERMUX_REPO/$filename" -o "$deb_path"
        fi
        extract_deb_payload "$deb_path" "$out_dir"
    done

    cat > "$out_dir/VERSION" <<EOF
termux
android-abi=$android_abi
termux-arch=$termux_arch
packages=${packages[*]}
EOF

    resolve_symlinks_for_android_assets "$out_dir"
    prune_nonessential_files "$out_dir"

    rm -rf "$work_dir"
    echo "[$android_abi] Installed to $out_dir"
    ls -la "$out_dir/bin" | head -20
}

mkdir -p "$ASSETS_ROOT"
for abi in "${ABIS[@]}"; do
    fetch_abi "$abi"
done

echo "Done. Native tools staged under $ASSETS_ROOT"
