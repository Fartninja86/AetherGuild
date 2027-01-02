#!/usr/bin/env bash
set -euo pipefail

SRC_ROOT="${1:-art_source/frontier_3d/textures}"
DST_ROOT="${2:-app/src/main/assets/frontier_3d/textures}"
DRY_RUN="${DRY_RUN:-0}"
ASSIGN_FLAG="${KTX_ASSIGN_FLAG:---assign-tf}"

if [[ "$DRY_RUN" != "1" ]] && ! command -v ktx >/dev/null 2>&1; then
  echo "Error: 'ktx' CLI (KTX-Software v4+) not found in PATH." >&2
  exit 1
fi

if [[ ! -d "$SRC_ROOT" ]]; then
  echo "Error: Source directory '$SRC_ROOT' does not exist." >&2
  exit 1
fi

mkdir -p "$DST_ROOT"

converted=0
skipped=0

# Expected filename pattern:
#   <domain>_<asset>_<variant>_<slot>.png
# Examples:
#   sec_rift_basin_rift_alb.png
#   sec_rift_basin_rift_nrm.png
#   sec_rift_basin_rift_orm.png
#   sec_rift_basin_rift_emi.png
#   sec_rift_basin_base_msk.png
while IFS= read -r -d '' src_file; do
  base_name="$(basename "$src_file")"
  stem="${base_name%.png}"
  slot="${stem##*_}"

  # Color space, Vulkan format & compression profile by PBR slot
  qlevel=192
  case "$slot" in
    alb|emi)
      transfer="srgb"
      vk_format="R8G8B8A8_SRGB"
      codec="uastc"
      ;;
    nrm)
      transfer="linear"
      vk_format="R8G8B8A8_UNORM"
      codec="uastc"
      ;;
    orm)
      transfer="linear"
      vk_format="R8G8B8A8_UNORM"
      codec="uastc"
      ;;
    msk|splat)
      transfer="linear"
      vk_format="R8G8B8A8_UNORM"
      codec="basis-lz"
      qlevel=192
      ;;
    *)
      echo "Skipping unrecognized slot '$slot' in $src_file" >&2
      skipped=$((skipped + 1))
      continue
      ;;
  esac

  # Optional ETC1S/BasisLZ override for distant sky/backdrop cards tagged *_far_*
  if [[ "$stem" == *"_far_"* && "$slot" == "alb" ]]; then
    codec="basis-lz"
    qlevel=160
  fi

  rel_path="${src_file#"$SRC_ROOT"/}"
  rel_dir="$(dirname "$rel_path")"
  if [[ "$rel_dir" == "." ]]; then
    out_dir="$DST_ROOT"
  else
    out_dir="$DST_ROOT/$rel_dir"
  fi
  out_file="$out_dir/${stem}.ktx2"

  if [[ "$codec" == "uastc" ]]; then
    cmd=(
      ktx create
      --format "$vk_format"
      --encode uastc
      --uastc-quality 2
      --zstd 18
      "$ASSIGN_FLAG" "$transfer"
      --generate-mipmap
      --mipmap-filter lanczos4
    )
    if [[ "$slot" == "nrm" ]]; then
      cmd+=(--normal-mode)
    fi
    cmd+=("$src_file" "$out_file")
  else
    cmd=(
      ktx create
      --format "$vk_format"
      --encode basis-lz
      --clevel 2
      --qlevel "$qlevel"
      "$ASSIGN_FLAG" "$transfer"
      --generate-mipmap
      --mipmap-filter lanczos4
      "$src_file"
      "$out_file"
    )
  fi

  if [[ "$DRY_RUN" == "1" ]]; then
    echo "[DRY_RUN] ${cmd[*]}"
  else
    # Skip re-encoding if output is newer than source
    if [[ -f "$out_file" && "$out_file" -nt "$src_file" ]]; then
      skipped=$((skipped + 1))
      continue
    fi
    mkdir -p "$out_dir"
    "${cmd[@]}"
    converted=$((converted + 1))
  fi
done < <(find "$SRC_ROOT" -type f -name '*.png' -print0 | sort -z)

echo "KTX2 bake complete: converted=$converted skipped=$skipped dst=$DST_ROOT"
