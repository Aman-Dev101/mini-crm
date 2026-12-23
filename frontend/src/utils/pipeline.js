export const STAGES = ['LEAD', 'QUALIFIED', 'WON', 'LOST']

export const STAGE_LABELS = {
  LEAD: 'Lead',
  QUALIFIED: 'Qualified',
  WON: 'Won',
  LOST: 'Lost',
}

// Mirrors DealStage.canMoveTo on the server. The server stays the source of truth.
export const ALLOWED_MOVES = {
  LEAD: ['QUALIFIED', 'LOST'],
  QUALIFIED: ['WON', 'LOST'],
  WON: [],
  LOST: [],
}

export const MOVE_LABELS = {
  QUALIFIED: 'Qualify',
  WON: 'Mark won',
  LOST: 'Mark lost',
}

export function isFinalStage(stage) {
  return ALLOWED_MOVES[stage].length === 0
}