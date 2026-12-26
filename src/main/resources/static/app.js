const MESSAGES = {
  'not-invited': 'Evolution is by invitation for now. If another of your Google accounts has the invitation, sign in with that one.',
  failed: 'The sign-in did not finish. Please try once more.',
};

const element = (id) => document.getElementById(id);

function showMessage(text) {
  element('message').textContent = text;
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

/** Titles are set as text, never as HTML, so a title cannot run code in the page. */
function showPlans(plans) {
  const items = plans.map((plan) => {
    const item = document.createElement('li');
    item.textContent = plan.title;
    return item;
  });
  element('plans').replaceChildren(...items);
  element('no-plans').hidden = plans.length > 0;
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
    const problem = await reply.json();
    showMessage(problem.errors ? `The title ${problem.errors[0].message}.` : problem.detail);
    return;
  }
  form.reset();
  showMessage('');
  await loadPlans();
}

async function signOut() {
  const reply = await post('/logout');
  if (!reply.ok) {
    throw new Error(`Signing out failed with status ${reply.status}`);
  }
  window.location.replace('/');
}

/** Runs an action and says so in plain words if it could not finish. */
function guarded(action) {
  return async (event) => {
    try {
      await action(event);
    } catch (error) {
      console.error(error);
      showMessage('That did not work. Please try again in a moment.');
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
  element('email').textContent = (await reply.json()).email;
  await loadPlans();
  element('signed-in').hidden = false;
}

element('new-plan').addEventListener('submit', guarded(addPlan));
element('sign-out').addEventListener('click', guarded(signOut));
guarded(start)();
