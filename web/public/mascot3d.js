const MASCOT_PALETTES = {
  FOX: {
    specular: "#A98BFF",
    main: "#744CE0",
    shadow: "#4E2CA8",
    deepShadow: "#32187A",
    bellyLight: "#FCF9FF",
    bellyShadow: "#D8CFF0",
    earInner: "#F5A6CA",
    nose: "#2B1B42",
    blush: "#FF8FB8",
  },
  MONKEY: {
    specular: "#D89D76",
    main: "#A26A46",
    shadow: "#7A4B2E",
    deepShadow: "#522F1B",
    bellyLight: "#FCE5D2",
    bellyShadow: "#E2BA9C",
    earInner: "#F7C5A8",
    nose: "#4A2A18",
    blush: "#FF9696",
  },
  BEAR: {
    specular: "#E3B28E",
    main: "#B57D56",
    shadow: "#8B5A38",
    deepShadow: "#5E3A22",
    bellyLight: "#FFF0E2",
    bellyShadow: "#E5C6AC",
    earInner: "#F4B89B",
    nose: "#3E2414",
    blush: "#FF98A6",
  },
  SQUIRREL: {
    specular: "#F5A575",
    main: "#C8693B",
    shadow: "#984822",
    deepShadow: "#682C11",
    bellyLight: "#FFF3E8",
    bellyShadow: "#EBC8AE",
    earInner: "#F7B596",
    nose: "#3E1E10",
    blush: "#FF8C94",
  },
  PANDA: {
    specular: "#FFFFFF",
    main: "#F4F0FA",
    shadow: "#D8CFE8",
    deepShadow: "#B6A8CF",
    bellyLight: "#FFFFFF",
    bellyShadow: "#E4DCEE",
    earInner: "#3A2C4F",
    nose: "#2B1B42",
    blush: "#FF96BC",
    patch: "#2E2142",
  },
  RABBIT: {
    specular: "#FFFFFF",
    main: "#F6EFFD",
    shadow: "#DCCCEE",
    deepShadow: "#B8A2D4",
    bellyLight: "#FFFFFF",
    bellyShadow: "#EADFF8",
    earInner: "#F8B6D2",
    nose: "#E86B9C",
    blush: "#FF9EC4",
  },
};

function renderMascot3DSvg(animalId, mood = "CALM", uidPrefix = "main") {
  const p = MASCOT_PALETTES[animalId] || MASCOT_PALETTES.FOX;
  const uid = `${uidPrefix}_${animalId}`;

  const isHappy = mood === "HAPPY" || mood === "CELEBRATE" || mood === "EATING";
  const mouthPath =
    mood === "EATING"
      ? `<ellipse cx="100" cy="111" rx="7" ry="6" fill="#E84688"/><ellipse cx="100" cy="113" rx="4" ry="2.5" fill="#FF9EBB"/>`
      : isHappy
      ? `<path d="M90 107 Q95 114 100 108 Q105 114 110 107" fill="none" stroke="${p.nose}" stroke-width="3.2" stroke-linecap="round"/>`
      : `<path d="M92 108 Q96 112 100 108 Q104 112 108 108" fill="none" stroke="${p.nose}" stroke-width="2.8" stroke-linecap="round"/>`;

  // Tail behind body
  let tailSvg = "";
  if (animalId === "FOX" || animalId === "SQUIRREL") {
    tailSvg = `
      <g class="mascot-tail">
        <path d="M134 150 C176 146, 186 102, 160 88 C144 80, 134 102, 130 124 Z" fill="url(#bodyGrad_${uid})"/>
        <path d="M158 90 C172 95, 174 112, 163 120 C156 112, 152 102, 158 90 Z" fill="url(#bellyGrad_${uid})"/>
      </g>
    `;
  } else if (animalId === "MONKEY") {
    tailSvg = `
      <path class="mascot-tail" d="M134 154 C172 154, 176 112, 156 106 C144 102, 142 118, 152 120" fill="none" stroke="url(#bodyGrad_${uid})" stroke-width="11" stroke-linecap="round"/>
    `;
  } else if (animalId === "RABBIT" || animalId === "PANDA" || animalId === "BEAR") {
    tailSvg = `<circle cx="142" cy="154" r="13" fill="url(#bellyGrad_${uid})"/>`;
  }

  // Ears
  let earsSvg = "";
  if (animalId === "FOX" || animalId === "SQUIRREL") {
    earsSvg = `
      <g>
        <path d="M52 72 L40 24 L82 48 Z" fill="url(#bodyGrad_${uid})" stroke="${p.shadow}" stroke-width="1.5" stroke-linejoin="round"/>
        <path d="M54 64 L47 34 L74 50 Z" fill="${p.earInner}"/>
        <path d="M148 72 L160 24 L118 48 Z" fill="url(#bodyGrad_${uid})" stroke="${p.shadow}" stroke-width="1.5" stroke-linejoin="round"/>
        <path d="M146 64 L153 34 L126 50 Z" fill="${p.earInner}"/>
      </g>
    `;
  } else if (animalId === "RABBIT") {
    earsSvg = `
      <g>
        <ellipse cx="74" cy="36" rx="14" ry="34" transform="rotate(-12 74 36)" fill="url(#bodyGrad_${uid})"/>
        <ellipse cx="74" cy="38" rx="7.5" ry="23" transform="rotate(-12 74 38)" fill="${p.earInner}"/>
        <ellipse cx="126" cy="36" rx="14" ry="34" transform="rotate(12 126 36)" fill="url(#bodyGrad_${uid})"/>
        <ellipse cx="126" cy="38" rx="7.5" ry="23" transform="rotate(12 126 38)" fill="${p.earInner}"/>
      </g>
    `;
  } else {
    const earFill = animalId === "PANDA" ? `fill="${p.patch}"` : `fill="url(#bodyGrad_${uid})"`;
    const innerFill = animalId === "PANDA" ? p.patch : p.earInner;
    earsSvg = `
      <g>
        <circle cx="55" cy="52" r="20" ${earFill}/>
        <circle cx="55" cy="52" r="11" fill="${innerFill}"/>
        <circle cx="145" cy="52" r="20" ${earFill}/>
        <circle cx="145" cy="52" r="11" fill="${innerFill}"/>
      </g>
    `;
  }

  // Face patches for Panda / Monkey / Fox
  let faceOverlay = "";
  if (animalId === "PANDA") {
    faceOverlay = `
      <ellipse cx="77" cy="90" rx="15" ry="12" transform="rotate(-18 77 90)" fill="${p.patch}"/>
      <ellipse cx="123" cy="90" rx="15" ry="12" transform="rotate(18 123 90)" fill="${p.patch}"/>
    `;
  } else if (animalId === "MONKEY") {
    faceOverlay = `
      <ellipse cx="83" cy="86" rx="22" ry="20" fill="url(#bellyGrad_${uid})"/>
      <ellipse cx="117" cy="86" rx="22" ry="20" fill="url(#bellyGrad_${uid})"/>
      <ellipse cx="100" cy="106" rx="34" ry="22" fill="url(#bellyGrad_${uid})"/>
    `;
  } else if (animalId === "FOX") {
    faceOverlay = `
      <path d="M52 94 Q74 126 100 124 Q126 126 148 94 Q126 106 100 100 Q74 106 52 94 Z" fill="url(#bellyGrad_${uid})" opacity="0.92"/>
    `;
  }

  const eyeSvg = isHappy && mood === "CELEBRATE"
    ? `
      <path d="M70 90 Q78 82 86 90" fill="none" stroke="#1E1336" stroke-width="4" stroke-linecap="round"/>
      <path d="M114 90 Q122 82 130 90" fill="none" stroke="#1E1336" stroke-width="4" stroke-linecap="round"/>
    `
    : `
      <g>
        <circle cx="78" cy="89" r="9.5" fill="#1E1336"/>
        <circle cx="74.5" cy="85.5" r="3.4" fill="#FFFFFF"/>
        <circle cx="81.5" cy="92.5" r="1.6" fill="#FFFFFF" opacity="0.85"/>
        <circle cx="122" cy="89" r="9.5" fill="#1E1336"/>
        <circle cx="118.5" cy="85.5" r="3.4" fill="#FFFFFF"/>
        <circle cx="125.5" cy="92.5" r="1.6" fill="#FFFFFF" opacity="0.85"/>
      </g>
    `;

  return `
    <svg viewBox="0 0 200 200" class="mascot-svg" aria-hidden="true">
      <defs>
        <radialGradient id="bodyGrad_${uid}" cx="35%" cy="28%" r="72%">
          <stop offset="0%" stop-color="${p.specular}"/>
          <stop offset="45%" stop-color="${p.main}"/>
          <stop offset="85%" stop-color="${p.shadow}"/>
          <stop offset="100%" stop-color="${p.deepShadow}"/>
        </radialGradient>
        <radialGradient id="headGrad_${uid}" cx="36%" cy="26%" r="72%">
          <stop offset="0%" stop-color="${p.specular}"/>
          <stop offset="48%" stop-color="${p.main}"/>
          <stop offset="86%" stop-color="${p.shadow}"/>
          <stop offset="100%" stop-color="${p.deepShadow}"/>
        </radialGradient>
        <radialGradient id="bellyGrad_${uid}" cx="40%" cy="30%" r="70%">
          <stop offset="0%" stop-color="${p.bellyLight}"/>
          <stop offset="100%" stop-color="${p.bellyShadow}"/>
        </radialGradient>
        <filter id="softShadow_${uid}" x="-20%" y="-20%" width="140%" height="140%">
          <feDropShadow dx="0" dy="8" stdDeviation="6" flood-color="#3E1C85" flood-opacity="0.22"/>
        </filter>
      </defs>

      <!-- Floor shadow -->
      <ellipse cx="100" cy="181" rx="52" ry="11" fill="#5D2FB8" opacity="0.16"/>

      <g filter="url(#softShadow_${uid})">
        ${tailSvg}

        <!-- Chubby Plush Body -->
        <ellipse cx="100" cy="144" rx="44" ry="36" fill="url(#bodyGrad_${uid})"/>
        <ellipse cx="100" cy="147" rx="28" ry="24" fill="url(#bellyGrad_${uid})"/>

        <!-- Cute Paws -->
        <ellipse cx="64" cy="146" rx="13" ry="10" transform="rotate(-20 64 146)" fill="url(#bodyGrad_${uid})"/>
        <ellipse cx="136" cy="146" rx="13" ry="10" transform="rotate(20 136 146)" fill="url(#bodyGrad_${uid})"/>
        <ellipse cx="78" cy="173" rx="15" ry="10" fill="url(#bodyGrad_${uid})"/>
        <ellipse cx="122" cy="173" rx="15" ry="10" fill="url(#bodyGrad_${uid})"/>

        <!-- Ears -->
        ${earsSvg}

        <!-- Chubby Head -->
        <ellipse cx="100" cy="88" rx="52" ry="44" fill="url(#headGrad_${uid})"/>
        <!-- Top glossy 3D highlight -->
        <ellipse cx="84" cy="58" rx="24" ry="10" transform="rotate(-14 84 58)" fill="#FFFFFF" opacity="0.26"/>

        ${faceOverlay}

        <!-- Snout -->
        <ellipse cx="100" cy="105" rx="20" ry="14" fill="url(#bellyGrad_${uid})"/>

        <!-- Rosy Blush Cheeks -->
        <ellipse cx="65" cy="102" rx="9" ry="5.5" fill="${p.blush}" opacity="0.52"/>
        <ellipse cx="135" cy="102" rx="9" ry="5.5" fill="${p.blush}" opacity="0.52"/>

        <!-- Glossy Eyes -->
        ${eyeSvg}

        <!-- Cute 3D Nose -->
        <ellipse cx="100" cy="99" rx="6.5" ry="4.5" fill="${p.nose}"/>
        <ellipse cx="98.5" cy="97.8" rx="2.2" ry="1.2" fill="#FFFFFF" opacity="0.55"/>

        <!-- Mouth -->
        ${mouthPath}
      </g>
    </svg>
  `;
}
