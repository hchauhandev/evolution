const MESSAGES = {
  'not-invited': 'Evolution is by invitation for now. If another of your Google accounts has the invitation, sign in with that one.',
  failed: 'The sign-in did not finish. Please try once more.',
};

const element = (id) => document.getElementById(id);

/** A form lower on the page has a place of its own, because on a phone the top of the page is out of sight. */
function showMessage(text, place = 'message') {
  element(place).textContent = text;
}

/** The server sets this cookie. Sending its value back proves that the request comes from this page. */
function csrfToken() {
  const cookie = document.cookie.split('; ').find((entry) => entry.startsWith('XSRF-TOKEN='));
  return cookie ? decodeURIComponent(cookie.slice('XSRF-TOKEN='.length)) : '';
}

function post(address, body) {
  return fetch(address, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'X-XSRF-TOKEN': csrfToken() },
    body: JSON.stringify(body ?? {}),
  });
}

function showSignedOut() {
  element('signed-in').hidden = true;
  element('signed-out').hidden = false;
}

/** Texts are set as text, never as HTML, so neither a person nor the AI can run code in the page. */
function showList(id, texts) {
  const items = texts.map((text) => {
    const item = document.createElement('li');
    item.textContent = text;
    return item;
  });
  element(id).replaceChildren(...items);
}

function showPlans(plans) {
  showList('plans', plans.map((plan) => plan.title));
  element('no-plans').hidden = plans.length > 0;
}

/** Names the value that was wrong, or else gives the server's own words. */
function showProblem(nameOfTheValue, problem, place) {
  showMessage(problem.errors ? `The ${nameOfTheValue} ${problem.errors[0].message}.` : problem.detail, place);
}

async function loadPlans() {
  const reply = await fetch('/api/plans');
  if (reply.status === 401) {
    showSignedOut();
    return;
  }
  if (!reply.ok) {
    throw new Error(`Loading the plans failed with status ${reply.status}`);
  }
  showPlans(await reply.json());
}

async function addPlan(event) {
  event.preventDefault();
  const form = event.currentTarget;
  const reply = await post('/api/plans', { title: form.elements.title.value });
  if (reply.status === 401) {
    showSignedOut();
    return;
  }
  if (!reply.ok) {
    showProblem('title', await reply.json());
    return;
  }
  form.reset();
  showMessage('');
  await loadPlans();
}

async function suggestStages(event) {
  event.preventDefault();
  const form = event.currentTarget;
  const button = form.querySelector('button');
  element('outline').hidden = true;
  showMessage('Thinking about your goal...', 'outline-message');
  // Every question uses up part of the day, so a second click must not ask it again.
  button.disabled = true;
  try {
    const reply = await post('/api/stage-outlines', { goal: form.elements.goal.value });
    if (reply.status === 401) {
      showSignedOut();
      return;
    }
    if (!reply.ok) {
      showProblem('goal', await reply.json(), 'outline-message');
      return;
    }
    const outline = await reply.json();
    element('outline-title').textContent = outline.title;
    showList('outline-stages', outline.stageNames);
    element('outline').hidden = false;
    showMessage('Here is a first idea of the way.', 'outline-message');
  } finally {
    button.disabled = false;
  }
}

async function signOut() {
  const reply = await post('/logout');
  if (!reply.ok) {
    throw new Error(`Signing out failed with status ${reply.status}`);
  }
  window.location.replace('/');
}

/** Runs an action and says so in plain words if it could not finish. */
function guarded(action, place) {
  return async (event) => {
    try {
      await action(event);
    } catch (error) {
      console.error(error);
      showMessage('That did not work. Please try again in a moment.', place);
    }
  };
}

async function start() {
  const outcome = new URLSearchParams(window.location.search).get('sign-in');
  if (outcome) {
    showMessage(MESSAGES[outcome] ?? MESSAGES.failed);
    window.history.replaceState(null, '', '/');
  }

  const reply = await fetch('/api/me');
  if (reply.status === 401) {
    showSignedOut();
    return;
  }
  if (!reply.ok) {
    throw new Error(`Asking who is signed in failed with status ${reply.status}`);
  }
  const me = await reply.json();
  element('email').textContent = me.email;
  element('suggestions').hidden = !me.aiEnabled;
  await loadPlans();
  element('signed-in').hidden = false;
}

element('new-plan').addEventListener('submit', guarded(addPlan));
element('new-outline').addEventListener('submit', guarded(suggestStages, 'outline-message'));
element('sign-out').addEventListener('click', guarded(signOut));
guarded(start)();
