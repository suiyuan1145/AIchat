const ROBOT_ERROR_EVENT = 'robot-error';

export function showRobotError(message = '接口访问异常') {
  window.dispatchEvent(new CustomEvent(ROBOT_ERROR_EVENT, { detail: { message } }));
}

export function onRobotError(handler) {
  window.addEventListener(ROBOT_ERROR_EVENT, handler);
  return () => window.removeEventListener(ROBOT_ERROR_EVENT, handler);
}
