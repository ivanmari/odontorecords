import { ToothFace } from './mouthdata';

export const PLANNED_COLOR = 'blue';
export const EXISTING_COLOR = 'red';
export const HEALTHY_COLOR = 'white';

/** Colour of the marks drawn over a tooth: planned treatments are blue, existing ones red. */
export function toothMarkerColor(planned: boolean): string {
  return planned ? PLANNED_COLOR : EXISTING_COLOR;
}

/** Colour of a single tooth face, white when it carries no treatment. */
export function toothFaceColor(face: ToothFace): string {
  if (face && face.filled) {
    return toothMarkerColor(!!face.planned);
  }
  return (face && face.color) || HEALTHY_COLOR;
}
